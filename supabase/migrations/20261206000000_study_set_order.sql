-- Apply after database/uc5_setup.sql and before starting an app that loads study-set order.
begin;

create table public.uc5_study_set_orders (
  user_id uuid primary key references auth.users(id) on delete cascade,
  revision bigint not null check (revision > 0),
  set_ids uuid[] not null
);

create table public.uc5_study_set_order_receipts (
  user_id uuid not null references auth.users(id) on delete cascade,
  operation_id uuid not null,
  expected_revision bigint not null check (expected_revision >= 0),
  set_ids uuid[] not null,
  revision bigint not null check (revision > 0),
  primary key (user_id, operation_id)
);

alter table public.uc5_study_set_orders enable row level security;
alter table public.uc5_study_set_order_receipts enable row level security;
create policy uc5_study_set_orders_owner on public.uc5_study_set_orders for all to authenticated
  using ((select auth.uid()) = user_id) with check ((select auth.uid()) = user_id);
create policy uc5_study_set_order_receipts_owner on public.uc5_study_set_order_receipts for all to authenticated
  using ((select auth.uid()) = user_id) with check ((select auth.uid()) = user_id);

revoke all on public.uc5_study_set_orders, public.uc5_study_set_order_receipts
  from public, anon, authenticated;
grant select, insert, update on public.uc5_study_set_orders to authenticated;
grant select, insert on public.uc5_study_set_order_receipts to authenticated;

create function public.uc5_save_study_set_order(
    p_operation_id uuid, p_expected_revision bigint, p_set_ids uuid[])
returns bigint language plpgsql security invoker set search_path = '' as $$
declare
  actor uuid := auth.uid();
  current_revision bigint;
  next_revision bigint;
  owned_ids uuid[];
  receipt public.uc5_study_set_order_receipts%rowtype;
begin
  if actor is null then raise exception 'Authentication required' using errcode = '42501'; end if;
  if p_operation_id is null or p_expected_revision is null or p_expected_revision < 0
      or p_set_ids is null or coalesce(array_ndims(p_set_ids), 1) <> 1
      or cardinality(p_set_ids) <> (select count(distinct id) from unnest(p_set_ids) as entry(id)) then
    raise exception 'Invalid study-set order' using errcode = '22023';
  end if;

  -- Serializes the first write even for accounts without an existing order row.
  perform pg_advisory_xact_lock(hashtextextended('uc5_study_set_order:' || actor::text, 0));
  select * into receipt from public.uc5_study_set_order_receipts
    where user_id = actor and operation_id = p_operation_id;
  if found then
    if receipt.expected_revision <> p_expected_revision or receipt.set_ids <> p_set_ids then
      raise exception 'Operation ID reused with different data' using errcode = '22023';
    end if;
    return receipt.revision;
  end if;

  select revision into current_revision from public.uc5_study_set_orders where user_id = actor for update;
  if coalesce(current_revision, 0) <> p_expected_revision then
    raise exception 'Study-set order changed since load' using errcode = '40001';
  end if;
  next_revision := p_expected_revision + 1;

  -- An immutable retry can mention sets deleted since capture. Drop absent IDs
  -- without probing ownership or touching study-set rows.
  select coalesce(array_agg(s.id order by entry.position), '{}'::uuid[]) into owned_ids
    from unnest(p_set_ids) with ordinality as entry(id, position)
    join public.uc5_study_sets s on s.id = entry.id and s.user_id = actor;

  insert into public.uc5_study_set_orders(user_id, revision, set_ids)
    values(actor, next_revision, owned_ids)
    on conflict (user_id) do update set revision = excluded.revision, set_ids = excluded.set_ids;
  insert into public.uc5_study_set_order_receipts(user_id, operation_id, expected_revision, set_ids, revision)
    values(actor, p_operation_id, p_expected_revision, p_set_ids, next_revision);
  return next_revision;
end;
$$;

revoke all on function public.uc5_save_study_set_order(uuid, bigint, uuid[]) from public, anon, authenticated;
grant execute on function public.uc5_save_study_set_order(uuid, bigint, uuid[]) to authenticated;

commit;
