import re
from pathlib import Path
p = Path(r'D:\\04-profile\\test\\house_pro\\code\\server\\src\\main\\java\\com\\housepro\\server\\service\\AdminHouseService.java')
t = p.read_text(encoding='utf-8')

sell_img = '''\n        if (req.getImages() != null) {\n            saveHouseImages(1, id, req.getImages());\n            any = true;\n        }'''

rent_img = '''\n        if (req.getImages() != null) {\n            saveHouseImages(2, id, req.getImages());\n            any = true;\n        }'''

# insert image block before agentId block in updateSell
t = re.sub(
    r'(public void updateSell\(Long id, HouseSellReq req, AdminSession session\) \{.*?if \(req\.getTags\(\) != null\) \{.*?\})(\n        if \(req\.getAgentId\(\) != null\) \{)',
    r'\1' + sell_img + r'\2',
    t,
    count=1,
    flags=re.DOTALL
)

# insert image block before agentId block in updateRent
t = re.sub(
    r'(public void updateRent\(Long id, HouseRentReq req, AdminSession session\) \{.*?if \(req\.getRooms\(\) != null\) \{.*?\})(\n        if \(req\.getAgentId\(\) != null\) \{)',
    r'\1' + rent_img + r'\2',
    t,
    count=1,
    flags=re.DOTALL
)

helper = '''\n    private void saveHouseImages(int houseType, Long houseId, List<HouseImageReq> images) {\n        houseImageMapper.delete(new QueryWrapper<HouseImage>()\n                .eq("house_type", houseType).eq("house_id", houseId));\n        if (images == null || images.isEmpty()) {\n            return;\n        }\n        int idx = 0;\n        for (HouseImageReq img : images) {\n            if (!StringUtils.hasText(img.getUrl())) {\n                continue;\n            }\n            HouseImage record = new HouseImage();\n            record.setHouseType(houseType);\n            record.setHouseId(houseId);\n            record.setUrl(img.getUrl());\n            record.setImgType(img.getImgType() != null ? img.getImgType() : 1);\n            record.setSort(img.getSort() != null ? img.getSort() : idx++);\n            houseImageMapper.insert(record);\n        }\n    }\n'''

if 'private void saveHouseImages' not in t:
    t = t.rstrip()
    if t.endswith('}'):
        t = t[:-1] + helper + '}\n'

p.write_text(t, encoding='utf-8')
print('done')
