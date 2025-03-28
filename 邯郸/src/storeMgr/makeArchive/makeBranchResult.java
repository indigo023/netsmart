package storeMgr.makeArchive;

import basic.BasicNumberUtil;
import basic.BasicParamString;
import basic.BasicSplitStringUtil;
import basic.BasicStringUtil;

import java.util.Map;

public class makeBranchResult  implements makeArchiveInterface
{
		public boolean makeResult(Map reqMap,String reguDesc,String classDesc)
		{
				boolean bRet = false;
				
				System.out.println("reguDesc:"+reguDesc+"---classDesc:"+classDesc);
				
				BasicSplitStringUtil split = new BasicSplitStringUtil();
				
				if(split.splitString(classDesc,","))
				{
						String split1 = split.getSplit1();
						String split2 = split.getSplit2();
						
						System.out.println("split1:"+split1);
						
						String resultDesc = BasicParamString.getParseString(reguDesc, reqMap);
						resultDesc = resultDesc.substring(BasicNumberUtil.getNumber(split1),BasicNumberUtil.getNumber(split2));
						
						System.out.println("resultDesc:"+resultDesc);
						
						resultDesc = (String)reqMap.get("ARCHIVE_OTHER_DESC")+resultDesc;
				
						if(BasicStringUtil.isNotNullString(resultDesc))
						{
								reqMap.put("ARCHIVE_OTHER_DESC",resultDesc);
								bRet = true;
						}
				}
				
				return bRet;
		}
}
