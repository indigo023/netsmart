package docftp.docTrigger;

public class DeleteFileTriggerOperator implements CustomFileTriggerInterface {
    @Override
    public boolean fileTriggerExecute(FileTriggerField field) {
        field.actionMessage("已提交的文件，不允许删除！");
        return false;
    }
}