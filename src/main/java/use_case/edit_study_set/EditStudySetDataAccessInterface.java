package use_case.edit_study_set;

/** Combined storage contract for wiring the three study set editing operations. */
public interface EditStudySetDataAccessInterface extends RenameStudySetStore, DeleteStudySetStore, ReorderStudySetStore { }
