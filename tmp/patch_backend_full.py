import os, re
from pathlib import Path
base = Path(r'D:\\04-profile\\test\\house_pro\\code\\server\\src\\main\\java\\com\\housepro\\server')

# 1. DictService add BigDecimal import
ds = base / 'service' / 'DictService.java'
txt = ds.read_text(encoding='utf-8')
if 'import java.math.BigDecimal;' not in txt:
    txt = txt.replace('import java.util.ArrayList;', 'import java.math.BigDecimal;\nimport java.util.ArrayList;')
    ds.write_text(txt, encoding='utf-8')
    print('added BigDecimal import to DictService')

# 2. Create HouseImageReq
hr = base / 'dto' / 'req' / 'HouseImageReq.java'
hr.write_text('''package com.housepro.server.dto.req;\n\nimport lombok.Data;\n\n/** 房源图片 */\n@Data\npublic class HouseImageReq {\n    private String url;\n    /** 1 室内 2 户型图 3 小区图 */\n    private Integer imgType;\n    private Integer sort;\n}\n''', encoding='utf-8')
print('created HouseImageReq')

# 3. Rewrite HouseSellReq
sr = base / 'dto' / 'req' / 'HouseSellReq.java'
sr.write_text('''package com.housepro.server.dto.req;\n\nimport lombok.Data;\n\nimport java.math.BigDecimal;\nimport java.util.List;\n\n/**\n * 出售房源新增/修改。\n * 修改时总价/单价/状态不生效——必须走 /price、/status 专用接口以写日志。\n */\n@Data\npublic class HouseSellReq {\n    private Long unitId;\n    private Long communityId;\n    private String title;\n    private String layout;\n    private BigDecimal area;\n    private String orientation;\n    private String floorInfo;\n    private BigDecimal totalPrice;\n    /** 单价（元/平），不传时按 总价/面积 自动计算 */\n    private BigDecimal unitPrice;\n    private String decoration;\n    private String tags;\n    /** 新增时可选，默认 1（上架） */\n    private Integer status;\n    /** 维护人 agent.id */\n    private Long agentId;\n    /** 房源图片 */\n    private List<HouseImageReq> images;\n}\n''', encoding='utf-8')
print('rewrote HouseSellReq')

# 4. Rewrite HouseRentReq
rr = base / 'dto' / 'req' / 'HouseRentReq.java'
rr.write_text('''package com.housepro.server.dto.req;\n\nimport lombok.Data;\n\nimport java.math.BigDecimal;\nimport java.util.List;\n\n/**\n * 出租房源新增/修改。\n * 修改时租金/状态不生效——必须走 /price、/status 专用接口以写日志。\n */\n@Data\npublic class HouseRentReq {\n    private Long unitId;\n    private Long communityId;\n    private String title;\n    private String layout;\n    private BigDecimal area;\n    private String orientation;\n    private String floorInfo;\n    private BigDecimal rentPrice;\n    private String deposit;\n    /** 1 整租 2 合租 */\n    private Integer rentType;\n    private String tags;\n    /** 新增时可选，默认 1（上架） */\n    private Integer status;\n    private Long agentId;\n    /** 合租时各房间信息 JSON */\n    private String rooms;\n    /** 房源图片 */\n    private List<HouseImageReq> images;\n}\n''', encoding='utf-8')
print('rewrote HouseRentReq')

# 5. AdminHouseService: save images
ahs = base / 'service' / 'AdminHouseService.java'
t = ahs.read_text(encoding='utf-8')
# add import HouseImageReq
if 'import com.housepro.server.dto.req.HouseImageReq;' not in t:
    t = t.replace('import com.housepro.server.dto.req.HouseRentReq;', 'import com.housepro.server.dto.req.HouseImageReq;\nimport com.housepro.server.dto.req.HouseRentReq;')
# after sell insert
if 'saveHouseImages(1, house.getId(), req.getImages());' not in t:
    t = t.replace('houseSellMapper.insert(house);\n        return house;', 'houseSellMapper.insert(house);\n        saveHouseImages(1, house.getId(), req.getImages());\n        return house;')
# after rent insert
if 'saveHouseImages(2, house.getId(), req.getImages());' not in t:
    t = t.replace('houseRentMapper.insert(house);\n        return house;', 'houseRentMapper.insert(house);\n        saveHouseImages(2, house.getId(), req.getImages());\n        return house;')
# update sell image block
sell_img_block = '''        if (req.getImages() != null) {
            saveHouseImages(1, id, req.getImages());
            any = true;
        }
'''
if 'saveHouseImages(1, id, req.getImages())' not in t:
    t = t.replace('        if (req.getTags() != null) {\n            update.setTags(req.getTags());\n            any = true;\n        }\n\n        if (req.getAgentId() != null) {', '''        if (req.getTags() != null) {
            update.setTags(req.getTags());
            any = true;
        }
\n''' + sell_img_block + '''\n        if (req.getAgentId() != null) {''')
# update rent image block
rent_img_block = '''        if (req.getImages() != null) {
            saveHouseImages(2, id, req.getImages());
            any = true;
        }
'''
if 'saveHouseImages(2, id, req.getImages())' not in t:
    t = t.replace('        if (req.getRooms() != null) {\n            update.setRooms(normalizeRooms(req.getRooms()));\n            any = true;\n        }\n\n        if (req.getAgentId() != null) {', '''        if (req.getRooms() != null) {
            update.setRooms(normalizeRooms(req.getRooms()));
            any = true;
        }
\n''' + rent_img_block + '''\n        if (req.getAgentId() != null) {''')
# add helper method before final close
helper = '''
    private void saveHouseImages(int houseType, Long houseId, List<HouseImageReq> images) {
        houseImageMapper.delete(new QueryWrapper<HouseImage>()
                .eq("house_type", houseType).eq("house_id", houseId));
        if (images == null || images.isEmpty()) {
            return;
        }
        int idx = 0;
        for (HouseImageReq img : images) {
            if (!StringUtils.hasText(img.getUrl())) {
                continue;
            }
            HouseImage record = new HouseImage();
            record.setHouseType(houseType);
            record.setHouseId(houseId);
            record.setUrl(img.getUrl());
            record.setImgType(img.getImgType() != null ? img.getImgType() : 1);
            record.setSort(img.getSort() != null ? img.getSort() : idx++);
            houseImageMapper.insert(record);
        }
    }
'''
if 'private void saveHouseImages' not in t:
    t = t.rstrip()
    if t.endswith('}'):
        t = t[:-1] + helper + '}\n'
    ahs.write_text(t, encoding='utf-8')
    print('updated AdminHouseService')
else:
    ahs.write_text(t, encoding='utf-8')
    print('updated AdminHouseService')

# 6. Create AdminUploadController
uc = base / 'controller' / 'AdminUploadController.java'
uc.write_text('''package com.housepro.server.controller;\n\nimport com.housepro.server.common.BizException;\nimport com.housepro.server.common.R;\nimport lombok.RequiredArgsConstructor;\nimport org.springframework.beans.factory.annotation.Value;\nimport org.springframework.web.bind.annotation.PostMapping;\nimport org.springframework.web.bind.annotation.RequestMapping;\nimport org.springframework.web.bind.annotation.RequestParam;\nimport org.springframework.web.bind.annotation.RestController;\nimport org.springframework.web.multipart.MultipartFile;\n\nimport java.io.IOException;\nimport java.nio.file.Files;\nimport java.nio.file.Path;\nimport java.nio.file.Paths;\nimport java.util.LinkedHashMap;\nimport java.util.Map;\nimport java.util.UUID;\n\n/** 管理端：图片上传 */\n@RestController\n@RequestMapping("/api/admin")\n@RequiredArgsConstructor\npublic class AdminUploadController {\n\n    @Value("${upload.path:/app/uploads}")\n    private String uploadPath;\n\n    @PostMapping("/upload")\n    public R<Map<String, String>> upload(@RequestParam("file") MultipartFile file) {\n        if (file == null || file.isEmpty()) {\n            throw new BizException("上传文件不能为空");\n        }\n        String original = file.getOriginalFilename();\n        String ext = "";\n        if (original != null && original.contains(".")) {\n            ext = original.substring(original.lastIndexOf('.'));\n        }\n        String filename = UUID.randomUUID().toString().replace("-", "") + ext;\n        try {\n            Path dir = Paths.get(uploadPath);\n            if (!Files.exists(dir)) {\n                Files.createDirectories(dir);\n        }\n            file.transferTo(dir.resolve(filename));\n        } catch (IOException e) {\n            throw new BizException("文件保存失败：" + e.getMessage());\n        }\n        Map<String, String> result = new LinkedHashMap<>();\n        result.put("url", "/uploads/" + filename);\n        result.put("filename", filename);\n        return R.ok(result);\n    }\n}\n''', encoding='utf-8')
print('created AdminUploadController')

# 7. WebConfig add resource handler
wc = base / 'config' / 'WebConfig.java'
t = wc.read_text(encoding='utf-8')
if 'addResourceHandlers' not in t:
    t = t.replace('import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;',
                  'import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;\nimport org.springframework.web.servlet.config.annotation.WebMvcConfigurer;')
    # insert before final close brace
    t = t.rstrip()
    if t.endswith('}'):
        t = t[:-1] + '''\n    @Override\n    public void addResourceHandlers(ResourceHandlerRegistry registry) {\n        registry.addResourceHandler("/uploads/**")\n                .addResourceLocations("file:/app/uploads/");\n    }\n}\n'''
    wc.write_text(t, encoding='utf-8')
    print('updated WebConfig')
