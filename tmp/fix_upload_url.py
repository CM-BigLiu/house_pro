from pathlib import Path
p = Path(r'D:\\04-profile\\test\\house_pro\\code\\server\\src\\main\\java\\com\\housepro\\server\\controller\\AdminUploadController.java')
t = p.read_text(encoding='utf-8')
# Add import for ServletUriComponentsBuilder
if 'import org.springframework.web.servlet.support.ServletUriComponentsBuilder;' not in t:
    t = t.replace('import org.springframework.web.bind.annotation.RequestParam;',
                  'import org.springframework.web.bind.annotation.RequestParam;\nimport org.springframework.web.servlet.support.ServletUriComponentsBuilder;')
# Replace result url building
old = '''        Map<String, String> result = new LinkedHashMap<>();\n        result.put("url", "/uploads/" + filename);\n        result.put("filename", filename);\n        return R.ok(result);'''
new = '''        String url = ServletUriComponentsBuilder.fromCurrentContextPath()\n                .path("/uploads/").path(filename).toUriString();\n        Map<String, String> result = new LinkedHashMap<>();\n        result.put("url", url);\n        result.put("filename", filename);\n        return R.ok(result);'''
if 'ServletUriComponentsBuilder.fromCurrentContextPath' not in t:
    t = t.replace(old, new)
p.write_text(t, encoding='utf-8')
print('updated AdminUploadController')
