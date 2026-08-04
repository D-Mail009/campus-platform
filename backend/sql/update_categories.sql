UPDATE item_post 
SET category = '电器' 
WHERE item_name LIKE '%风扇%' OR item_name LIKE '%电扇%' OR item_name LIKE '%落地扇%' OR item_name LIKE '%台扇%' OR item_name LIKE '%电熨斗%';

UPDATE item_post 
SET category = '雨具' 
WHERE item_name LIKE '%雨伞%' OR item_name LIKE '%伞%' OR item_name LIKE '%遮阳伞%';

UPDATE item_post 
SET category = '工具' 
WHERE item_name LIKE '%剪刀%' OR item_name LIKE '%剪子%';

UPDATE item_post 
SET category = '电子产品' 
WHERE item_name LIKE '%手机%' OR item_name LIKE '%电话%' OR item_name LIKE '%iPhone%' OR item_name LIKE '%华为%' OR item_name LIKE '%小米%' OR item_name LIKE '%电脑%' OR item_name LIKE '%平板%';

UPDATE item_post 
SET category = '体育用品' 
WHERE item_name LIKE '%球%' OR item_name LIKE '%球拍%' OR item_name LIKE '%篮球%' OR item_name LIKE '%足球%' OR item_name LIKE '%羽毛球%';

UPDATE item_post 
SET category = '文具' 
WHERE item_name LIKE '%笔%' OR item_name LIKE '%笔记本%' OR item_name LIKE '%书本%' OR item_name LIKE '%书%';

UPDATE item_post 
SET category = '证件' 
WHERE item_name LIKE '%证%' OR item_name LIKE '%卡%' OR item_name LIKE '%身份证%' OR item_name LIKE '%学生证%';

UPDATE item_post 
SET category = '钥匙' 
WHERE item_name LIKE '%钥匙%';

UPDATE item_post 
SET category = '箱包' 
WHERE item_name LIKE '%包%' OR item_name LIKE '%钱包%' OR item_name LIKE '%书包%';

UPDATE item_post 
SET category = '衣物' 
WHERE item_name LIKE '%衣服%' OR item_name LIKE '%鞋%' OR item_name LIKE '%帽%' OR item_name LIKE '%围巾%';

UPDATE item_post 
SET category = '化妆品' 
WHERE item_name LIKE '%化妆品%' OR item_name LIKE '%口红%' OR item_name LIKE '%护肤品%';

UPDATE item_post 
SET category = '食品' 
WHERE item_name LIKE '%零食%' OR item_name LIKE '%饮料%' OR item_name LIKE '%水%';

UPDATE item_post 
SET category = '个人物品' 
WHERE category = '其他' 
AND item_name NOT LIKE '%风扇%' 
AND item_name NOT LIKE '%电扇%' 
AND item_name NOT LIKE '%落地扇%' 
AND item_name NOT LIKE '%台扇%' 
AND item_name NOT LIKE '%电熨斗%' 
AND item_name NOT LIKE '%雨伞%' 
AND item_name NOT LIKE '%伞%' 
AND item_name NOT LIKE '%遮阳伞%' 
AND item_name NOT LIKE '%剪刀%' 
AND item_name NOT LIKE '%剪子%' 
AND item_name NOT LIKE '%手机%' 
AND item_name NOT LIKE '%电话%' 
AND item_name NOT LIKE '%iPhone%' 
AND item_name NOT LIKE '%华为%' 
AND item_name NOT LIKE '%小米%' 
AND item_name NOT LIKE '%电脑%' 
AND item_name NOT LIKE '%平板%' 
AND item_name NOT LIKE '%球%' 
AND item_name NOT LIKE '%球拍%' 
AND item_name NOT LIKE '%篮球%' 
AND item_name NOT LIKE '%足球%' 
AND item_name NOT LIKE '%羽毛球%' 
AND item_name NOT LIKE '%笔%' 
AND item_name NOT LIKE '%笔记本%' 
AND item_name NOT LIKE '%书本%' 
AND item_name NOT LIKE '%书%' 
AND item_name NOT LIKE '%证%' 
AND item_name NOT LIKE '%卡%' 
AND item_name NOT LIKE '%身份证%' 
AND item_name NOT LIKE '%学生证%' 
AND item_name NOT LIKE '%钥匙%' 
AND item_name NOT LIKE '%包%' 
AND item_name NOT LIKE '%钱包%' 
AND item_name NOT LIKE '%书包%' 
AND item_name NOT LIKE '%衣服%' 
AND item_name NOT LIKE '%鞋%' 
AND item_name NOT LIKE '%帽%' 
AND item_name NOT LIKE '%围巾%' 
AND item_name NOT LIKE '%化妆品%' 
AND item_name NOT LIKE '%口红%' 
AND item_name NOT LIKE '%护肤品%' 
AND item_name NOT LIKE '%零食%' 
AND item_name NOT LIKE '%饮料%' 
AND item_name NOT LIKE '%水%';