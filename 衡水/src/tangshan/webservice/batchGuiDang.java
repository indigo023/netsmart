package tangshan.webservice;

import javax.activation.DataHandler;

public abstract interface batchGuiDang
{
  public abstract String guiDangRequest(String reqTime,String reqMan);

  public abstract String guiDangBatchFile(String ywdataCount, DataHandler dataHandler);

}