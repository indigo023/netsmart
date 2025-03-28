package docftp.docTrigger;

import org.apache.log4j.Logger;

public class RecordCommitTran implements CustomFileTriggerInterface {
    public boolean fileTriggerExecute(FileTriggerField field) {
        final Logger log = Logger.getLogger(RecordCommitTran.class.getName());
        RecordAppendFile.extracted(field,"提交",log);
        return true;
    }
}
