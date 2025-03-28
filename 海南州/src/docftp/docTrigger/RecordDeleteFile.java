package docftp.docTrigger;

import org.apache.log4j.Logger;

public class RecordDeleteFile implements CustomFileTriggerInterface {
    public boolean fileTriggerExecute(FileTriggerField field) {
        final Logger log = Logger.getLogger(RecordDeleteFile.class.getName());
        RecordAppendFile.extracted(field,"删除文件",log);
        return true;
    }
}
