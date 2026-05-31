-- =====================================================
-- 验证SRT文件是否生成的诊断SQL
-- 用途：检查11-4功能是否正常工作
-- =====================================================

-- 1. 查看最近生成的字幕记录
SELECT '=== 最近10条字幕记录 ===' AS info;
SELECT 
    fs.id,
    fs.filetrans_id,
    fs.`index`,
    fs.begin,
    fs.end,
    LEFT(fs.text, 30) AS text_preview,
    fs.created_at
FROM filetrans_subtitle fs
ORDER BY fs.created_at DESC
LIMIT 10;

-- 2. 按filetrans_id分组统计字幕数量
SELECT '=== 各文件字幕数量统计 ===' AS info;
SELECT 
    filetrans_id,
    COUNT(*) AS subtitle_count,
    MIN(created_at) AS first_subtitle_time,
    MAX(created_at) AS last_subtitle_time
FROM filetrans_subtitle
GROUP BY filetrans_id
ORDER BY last_subtitle_time DESC
LIMIT 5;

-- 3. 检查对应的filetrans记录状态
SELECT '=== 文件识别状态 ===' AS info;
SELECT 
    f.id,
    f.name,
    f.status,
    f.trans_status_code,
    f.task_id,
    f.created_at,
    f.updated_at,
    (SELECT COUNT(*) FROM filetrans_subtitle WHERE filetrans_id = f.id) AS subtitle_count,
    CASE 
        WHEN (SELECT COUNT(*) FROM filetrans_subtitle WHERE filetrans_id = f.id) > 0 
            THEN '✅ 已生成字幕'
        ELSE '❌ 无字幕数据'
    END AS subtitle_status
FROM filetrans f
WHERE f.id IN (
    SELECT DISTINCT filetrans_id 
    FROM filetrans_subtitle 
    ORDER BY created_at DESC 
    LIMIT 5
)
ORDER BY f.updated_at DESC;

-- 4. 本地文件系统检查提示
SELECT '=== 下一步操作建议 ===' AS info;
SELECT 
    '请检查以下路径是否存在SRT文件：' AS step1,
    'D:\\springboot\\srt\\' AS path_to_check,
    '文件命名规则：{filetransId}.srt' AS filename_format,
    '示例：D:\\springboot\\srt\\2054533998583492608.srt' AS example_file;
