package storeMgr.makeArchive;

import basic.BasicStringUtil;

import java.util.Map;

public class makePointResult  implements makeArchiveInterface
{
		public boolean makeResult(Map reqMap,String reguDesc,String classDesc)
		{
				boolean bRet = false;
				
				System.out.println("reguDesc:"+reguDesc+"---classDesc:"+classDesc);

				String resultDesc = (String)reqMap.get("ARCHIVE_OTHER_DESC")+"·";
		
				if(BasicStringUtil.isNotNullString(resultDesc))
				{
						reqMap.put("ARCHIVE_OTHER_DESC",resultDesc);
						bRet = true;
				}
				
				
				return bRet;
		}
}
