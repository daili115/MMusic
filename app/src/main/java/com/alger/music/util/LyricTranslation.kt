package com.alger.music.util

import com.alger.music.data.model.LyricText

/**
 * 歌词翻译工具类
 * 提供简繁转换、歌词翻译合并等功能
 * 
 * 注意：Android端不使用OpenCC，而是使用内置的简繁转换映射表
 */
object LyricTranslation {

    /**
     * 翻译引擎类型
     */
    enum class TranslationEngine {
        NONE,       // 不翻译
        OPENCC      // OpenCC简繁转换（Android端使用内置映射）
    }

    // 简繁转换映射表（常用字）
    private val simplifiedToTraditional = mapOf(
        // 常用简繁对照表
        "爱" to "愛", "被" to "被", "并" to "並", "才" to "才", "场" to "場",
        "车" to "車", "成" to "成", "出" to "出", "处" to "處", "从" to "從",
        "当" to "當", "道" to "道", "得" to "得", "地" to "地", "点" to "點",
        "电" to "電", "动" to "動", "对" to "對", "发" to "發", "方" to "方",
        "分" to "分", "风" to "風", "个" to "個", "给" to "給", "关" to "關",
        "过" to "過", "还" to "還", "好" to "好", "会" to "會", "家" to "家",
        "见" to "見", "经" to "經", "开" to "開", "看" to "看", "来" to "來",
        "乐" to "樂", "里" to "里", "两" to "兩", "亮" to "亮", "马" to "馬",
        "么" to "麼", "美" to "美", "门" to "門", "名" to "名", "那" to "那",
        "能" to "能", "你" to "你", "年" to "年", "起" to "起", "气" to "氣",
        "前" to "前", "钱" to "錢", "情" to "情", "去" to "去", "人" to "人",
        "日" to "日", "说" to "說", "时" to "時", "事" to "事", "是" to "是",
        "书" to "書", "水" to "水", "他" to "他", "她" to "她", "天" to "天",
        "听" to "聽", "万" to "萬", "为" to "為", "我" to "我", "无" to "無",
        "物" to "物", "学" to "學", "一" to "一", "以" to "以", "意" to "意",
        "义" to "義", "有" to "有", "于" to "於", "与" to "與", "语" to "語",
        "月" to "月", "这" to "這", "中" to "中", "着" to "著", "自" to "自",
        "字" to "字", "走" to "走", "作" to "作", "做" to "做", "把" to "把",
        "别" to "別", "边" to "邊", "变" to "變", "表" to "表", "不" to "不",
        "步" to "步", "部" to "部", "长" to "長", "常" to "常", "城" to "城",
        "处" to "處", "传" to "傳", "词" to "詞", "大" to "大", "但" to "但",
        "到" to "到", "得" to "得", "的" to "的", "等" to "等", "都" to "都",
        "儿" to "兒", "而" to "而", "尔" to "爾", "发" to "發", "方" to "方",
        "飞" to "飛", "风" to "風", "歌" to "歌", "工" to "工", "公" to "公",
        "过" to "過", "国" to "國", "好" to "好", "号" to "號", "后" to "後",
        "话" to "話", "回" to "回", "会" to "會", "活" to "活", "家" to "家",
        "间" to "間", "见" to "見", "交" to "交", "教" to "教", "叫" to "叫",
        "接" to "接", "结" to "結", "进" to "進", "经" to "經", "久" to "久",
        "九" to "九", "开" to "開", "看" to "看", "可" to "可", "老" to "老",
        "里" to "里", "理" to "理", "力" to "力", "利" to "利", "连" to "連",
        "两" to "兩", "亮" to "亮", "林" to "林", "路" to "路", "妈" to "媽",
        "吗" to "嗎", "么" to "麼", "没" to "沒", "美" to "美", "妹" to "妹",
        "门" to "門", "们" to "們", "名" to "名", "明" to "明", "那" to "那",
        "奶" to "奶", "南" to "南", "男" to "男", "你" to "你", "年" to "年",
        "娘" to "娘", "牛" to "牛", "农" to "農", "女" to "女", "欧" to "歐",
        "怕" to "怕", "平" to "平", "气" to "氣", "千" to "千", "前" to "前",
        "钱" to "錢", "亲" to "親", "去" to "去", "却" to "卻", "让" to "讓",
        "人" to "人", "认" to "認", "日" to "日", "三" to "三", "色" to "色",
        "山" to "山", "上" to "上", "声" to "聲", "生" to "生", "十" to "十",
        "时" to "時", "事" to "事", "是" to "是", "手" to "手", "书" to "書",
        "树" to "樹", "说" to "說", "思" to "思", "死" to "死", "四" to "四",
        "它" to "它", "他" to "他", "她" to "她", "台" to "台", "天" to "天",
        "听" to "聽", "同" to "同", "头" to "頭", "万" to "萬", "王" to "王",
        "为" to "為", "文" to "文", "我" to "我", "五" to "五", "物" to "物",
        "西" to "西", "习" to "習", "下" to "下", "先" to "先", "相" to "相",
        "想" to "想", "小" to "小", "笑" to "笑", "些" to "些", "心" to "心",
        "新" to "新", "信" to "信", "星" to "星", "学" to "學", "雪" to "雪",
        "言" to "言", "眼" to "眼", "样" to "樣", "要" to "要", "也" to "也",
        "一" to "一", "意" to "意", "义" to "義", "英" to "英", "用" to "用",
        "有" to "有", "又" to "又", "于" to "於", "与" to "與", "语" to "語",
        "雨" to "雨", "元" to "元", "月" to "月", "云" to "雲", "再" to "再",
        "在" to "在", "早" to "早", "着" to "著", "这" to "這", "真" to "真",
        "正" to "正", "知" to "知", "中" to "中", "种" to "種", "重" to "重",
        "主" to "主", "住" to "住", "子" to "子", "字" to "字", "自" to "自",
        "走" to "走", "最" to "最", "左" to "左", "作" to "作", "做" to "做",
        // 常用词组
        "什么" to "什麼", "这个" to "這個", "那个" to "那個", "这里" to "這裡",
        "那里" to "那裡", "哪里" to "哪裡", "怎么" to "怎麼", "为什么" to "為什麼",
        "因为" to "因為", "所以" to "所以", "但是" to "但是", "而且" to "而且",
        "或者" to "或者", "虽然" to "雖然", "如果" to "如果", "只要" to "只要",
        "一定" to "一定", "可能" to "可能", "应该" to "應該", "必须" to "必須",
        "可以" to "可以", "不能" to "不能", "没有" to "沒有", "已经" to "已經",
        "正在" to "正在", "开始" to "開始", "结束" to "結束", "继续" to "繼續",
        "停止" to "停止", "完成" to "完成", "准备" to "準備", "等待" to "等待",
        "希望" to "希望", "喜欢" to "喜歡", "爱" to "愛", "恨" to "恨", "想念" to "想念",
        "知道" to "知道", "明白" to "明白", "理解" to "理解", "认为" to "認為",
        "相信" to "相信", "感觉" to "感覺", "觉得" to "覺得", "发现" to "發現",
        "看到" to "看到", "听到" to "聽到", "想到" to "想到", "遇到" to "遇到",
        "得到" to "得到", "失去" to "失去", "获得" to "獲得", "拥有" to "擁有",
        "需要" to "需要", "想要" to "想要", "决定" to "決定", "选择" to "選擇",
        "改变" to "改變", "保持" to "保持", "增加" to "增加", "减少" to "減少",
        "提高" to "提高", "降低" to "降低", "扩大" to "擴大", "缩小" to "縮小",
        "开始" to "開始", "结束" to "結束", "过程" to "過程", "结果" to "結果",
        "原因" to "原因", "目的" to "目的", "意义" to "意義", "价值" to "價值",
        "问题" to "問題", "答案" to "答案", "方法" to "方法", "方式" to "方式",
        "机会" to "機會", "挑战" to "挑戰", "困难" to "困難", "容易" to "容易",
        "成功" to "成功", "失败" to "失敗", "努力" to "努力", "坚持" to "堅持",
        "勇敢" to "勇敢", "聪明" to "聰明", "美丽" to "美麗", "善良" to "善良",
        "诚实" to "誠實", "谦虚" to "謙虛", "骄傲" to "驕傲", "自私" to "自私",
        "快乐" to "快樂", "悲伤" to "悲傷", "愤怒" to "憤怒", "恐惧" to "恐懼",
        "惊讶" to "驚訝", "失望" to "失望", "满意" to "滿意", "幸福" to "幸福",
        "痛苦" to "痛苦", "烦恼" to "煩惱", "忧虑" to "憂慮", "压力" to "壓力",
        "放松" to "放鬆", "休息" to "休息", "工作" to "工作", "学习" to "學習",
        "生活" to "生活", "家庭" to "家庭", "朋友" to "朋友", "爱情" to "愛情",
        "婚姻" to "婚姻", "孩子" to "孩子", "父母" to "父母", "兄弟" to "兄弟",
        "姐妹" to "姐妹", "亲戚" to "親戚", "邻居" to "鄰居", "同事" to "同事",
        "老板" to "老闆", "员工" to "員工", "客户" to "客戶", "伙伴" to "夥伴",
        "团队" to "團隊", "组织" to "組織", "公司" to "公司", "企业" to "企業",
        "学校" to "學校", "医院" to "醫院", "银行" to "銀行", "商店" to "商店",
        "餐厅" to "餐廳", "酒店" to "酒店", "机场" to "機場", "车站" to "車站",
        "公园" to "公園", "广场" to "廣場", "街道" to "街道", "城市" to "城市",
        "国家" to "國家", "世界" to "世界", "地球" to "地球", "宇宙" to "宇宙",
        "自然" to "自然", "环境" to "環境", "气候" to "氣候", "天气" to "天氣",
        "季节" to "季節", "春天" to "春天", "夏天" to "夏天", "秋天" to "秋天",
        "冬天" to "冬天", "早晨" to "早晨", "中午" to "中午", "晚上" to "晚上",
        "白天" to "白天", "黑夜" to "黑夜", "阳光" to "陽光", "月亮" to "月亮",
        "星星" to "星星", "云" to "雲", "雨" to "雨", "雪" to "雪", "风" to "風",
        "雷" to "雷", "电" to "電", "火" to "火", "水" to "水", "山" to "山",
        "河" to "河", "湖" to "湖", "海" to "海", "岛" to "島", "森林" to "森林",
        "花" to "花", "草" to "草", "树" to "樹", "动物" to "動物", "植物" to "植物",
        "人" to "人", "男人" to "男人", "女人" to "女人", "老人" to "老人", "小孩" to "小孩",
        "身体" to "身體", "头" to "頭", "手" to "手", "脚" to "腳", "眼睛" to "眼睛",
        "耳朵" to "耳朵", "鼻子" to "鼻子", "嘴巴" to "嘴巴", "牙齿" to "牙齒",
        "头发" to "頭髮", "皮肤" to "皮膚", "心脏" to "心臟", "血液" to "血液",
        "健康" to "健康", "疾病" to "疾病", "治疗" to "治療", "药物" to "藥物",
        "食物" to "食物", "饮料" to "飲料", "水果" to "水果", "蔬菜" to "蔬菜",
        "肉" to "肉", "鱼" to "魚", "蛋" to "蛋", "米饭" to "米飯", "面条" to "麵條",
        "面包" to "麵包", "蛋糕" to "蛋糕", "糖果" to "糖果", "巧克力" to "巧克力",
        "咖啡" to "咖啡", "茶" to "茶", "酒" to "酒", "牛奶" to "牛奶", "果汁" to "果汁",
        "衣服" to "衣服", "裤子" to "褲子", "鞋子" to "鞋子", "帽子" to "帽子",
        "眼镜" to "眼鏡", "手表" to "手錶", "手机" to "手機", "电脑" to "電腦",
        "电视" to "電視", "音乐" to "音樂", "电影" to "電影", "游戏" to "遊戲",
        "运动" to "運動", "旅行" to "旅行", "旅游" to "旅遊", "度假" to "度假",
        "阅读" to "閱讀", "写作" to "寫作", "绘画" to "繪畫", "摄影" to "攝影",
        "唱歌" to "唱歌", "跳舞" to "跳舞", "表演" to "表演", "创作" to "創作",
        "设计" to "設計", "发明" to "發明", "研究" to "研究", "实验" to "實驗",
        "科学" to "科學", "技术" to "技術", "工程" to "工程", "数学" to "數學",
        "物理" to "物理", "化学" to "化學", "生物" to "生物", "地理" to "地理",
        "历史" to "歷史", "文学" to "文學", "艺术" to "藝術", "哲学" to "哲學",
        "宗教" to "宗教", "政治" to "政治", "经济" to "經濟", "法律" to "法律",
        "教育" to "教育", "文化" to "文化", "传统" to "傳統", "现代" to "現代",
        "过去" to "過去", "现在" to "現在", "未来" to "未來", "时间" to "時間",
        "空间" to "空間", "距离" to "距離", "速度" to "速度", "方向" to "方向",
        "位置" to "位置", "大小" to "大小", "重量" to "重量", "颜色" to "顏色",
        "形状" to "形狀", "数量" to "數量", "质量" to "質量", "价格" to "價格",
        "金钱" to "金錢", "财富" to "財富", "贫穷" to "貧窮", "富有" to "富有",
        "权利" to "權利", "责任" to "責任", "义务" to "義務", "自由" to "自由",
        "平等" to "平等", "公正" to "公正", "和平" to "和平", "战争" to "戰爭",
        "安全" to "安全", "危险" to "危險", "保护" to "保護", "攻击" to "攻擊",
        "防御" to "防禦", "胜利" to "勝利", "失败" to "失敗", "竞争" to "競爭",
        "合作" to "合作", "分享" to "分享", "帮助" to "幫助", "支持" to "支持",
        "反对" to "反對", "同意" to "同意", "拒绝" to "拒絕", "接受" to "接受",
        "请求" to "請求", "建议" to "建議", "意见" to "意見", "评论" to "評論",
        "批评" to "批評", "表扬" to "表揚", "鼓励" to "鼓勵", "警告" to "警告",
        "提醒" to "提醒", "通知" to "通知", "消息" to "消息", "信息" to "信息",
        "新闻" to "新聞", "报道" to "報導", "故事" to "故事", "传说" to "傳說",
        "神话" to "神話", "童话" to "童話", "小说" to "小說", "诗歌" to "詩歌",
        "散文" to "散文", "戏剧" to "戲劇", "歌剧" to "歌劇", "舞蹈" to "舞蹈",
        "音乐" to "音樂", "歌曲" to "歌曲", "旋律" to "旋律", "节奏" to "節奏",
        "音符" to "音符", "乐器" to "樂器", "钢琴" to "鋼琴", "吉他" to "吉他",
        "小提琴" to "小提琴", "大提琴" to "大提琴", "鼓" to "鼓", "笛子" to "笛子",
        "歌手" to "歌手", "演员" to "演員", "导演" to "導演", "编剧" to "編劇",
        "作家" to "作家", "诗人" to "詩人", "画家" to "畫家", "雕塑家" to "雕塑家",
        "建筑师" to "建築師", "设计师" to "設計師", "工程师" to "工程師",
        "医生" to "醫生", "护士" to "護士", "老师" to "老師", "学生" to "學生",
        "教授" to "教授", "研究员" to "研究員", "科学家" to "科學家", "发明家" to "發明家",
        "企业家" to "企業家", "商人" to "商人", "农民" to "農民", "工人" to "工人",
        "军人" to "軍人", "警察" to "警察", "法官" to "法官", "律师" to "律師",
        "政治家" to "政治家", "外交官" to "外交官", "运动员" to "運動員", "教练" to "教練",
        "裁判" to "裁判", "观众" to "觀眾", "粉丝" to "粉絲", "听众" to "聽眾",
        "读者" to "讀者", "用户" to "用戶", "顾客" to "顧客", "乘客" to "乘客",
        "游客" to "遊客", "访客" to "訪客", "主人" to "主人", "客人" to "客人",
        "领导" to "領導", "下属" to "下屬", "同事" to "同事", "同学" to "同學",
        "校友" to "校友", "战友" to "戰友", "队友" to "隊友", "对手" to "對手",
        "敌人" to "敵人", "朋友" to "朋友", "知己" to "知己", "闺蜜" to "闺蜜",
        "兄弟" to "兄弟", "姐妹" to "姐妹", "父母" to "父母", "子女" to "子女",
        "丈夫" to "丈夫", "妻子" to "妻子", "恋人" to "戀人", "伴侣" to "伴侶",
        "单身" to "單身", "结婚" to "結婚", "离婚" to "離婚", "恋爱" to "戀愛",
        "分手" to "分手", "复合" to "復合", "表白" to "表白", "求婚" to "求婚",
        "婚礼" to "婚禮", "蜜月" to "蜜月", "纪念日" to "紀念日", "生日" to "生日",
        "节日" to "節日", "假期" to "假期", "周末" to "週末", "工作日" to "工作日",
        "日程" to "日程", "计划" to "計劃", "目标" to "目標", "梦想" to "夢想",
        "愿望" to "願望", "期待" to "期待", "回忆" to "回憶", "经历" to "經歷",
        "故事" to "故事", "传奇" to "傳奇", "奇迹" to "奇蹟", "神话" to "神話",
        "命运" to "命運", "缘分" to "緣分", "运气" to "運氣", "机会" to "機會",
        "选择" to "選擇", "决定" to "決定", "行动" to "行動", "结果" to "結果",
        "成功" to "成功", "失败" to "失敗", "努力" to "努力", "坚持" to "堅持",
        "放弃" to "放棄", "继续" to "繼續", "开始" to "開始", "结束" to "結束",
        "暂停" to "暫停", "恢复" to "恢復", "重启" to "重啟", "关闭" to "關閉",
        "打开" to "打開", "保存" to "保存", "删除" to "刪除", "编辑" to "編輯",
        "复制" to "複製", "粘贴" to "貼上", "剪切" to "剪下", "撤销" to "撤銷",
        "重做" to "重做", "查找" to "查找", "替换" to "替換", "排序" to "排序",
        "过滤" to "過濾", "分组" to "分組", "统计" to "統計", "分析" to "分析",
        "计算" to "計算", "测量" to "測量", "测试" to "測試", "验证" to "驗證",
        "确认" to "確認", "取消" to "取消", "提交" to "提交", "接收" to "接收",
        "发送" to "發送", "传输" to "傳輸", "下载" to "下載", "上传" to "上傳",
        "同步" to "同步", "备份" to "備份", "恢复" to "恢復", "更新" to "更新",
        "安装" to "安裝", "卸载" to "卸載", "启动" to "啟動", "停止" to "停止",
        "运行" to "運行", "调试" to "調試", "优化" to "優化", "改进" to "改進",
        "修复" to "修復", "维护" to "維護", "升级" to "升級", "降级" to "降級",
        "兼容" to "兼容", "支持" to "支持", "限制" to "限制", "允许" to "允許",
        "禁止" to "禁止", "启用" to "啟用", "禁用" to "禁用", "激活" to "激活",
        "注销" to "註銷", "登录" to "登錄", "注册" to "註冊", "退出" to "退出",
        "账户" to "賬戶", "密码" to "密碼", "验证" to "驗證", "授权" to "授權",
        "权限" to "權限", "角色" to "角色", "身份" to "身份", "认证" to "認證",
        "安全" to "安全", "隐私" to "隱私", "保密" to "保密", "公开" to "公開",
        "分享" to "分享", "传播" to "傳播", "推广" to "推廣", "宣传" to "宣傳",
        "广告" to "廣告", "营销" to "營銷", "销售" to "銷售", "购买" to "購買",
        "订单" to "訂單", "支付" to "支付", "退款" to "退款", "发票" to "發票",
        "合同" to "合同", "协议" to "協議", "条款" to "條款", "规定" to "規定",
        "政策" to "政策", "制度" to "制度", "规则" to "規則", "标准" to "標準",
        "规范" to "規範", "流程" to "流程", "步骤" to "步驟", "方法" to "方法",
        "技巧" to "技巧", "经验" to "經驗", "知识" to "知識", "技能" to "技能",
        "能力" to "能力", "素质" to "素質", "修养" to "修養", "品德" to "品德",
        "性格" to "性格", "个性" to "個性", "风格" to "風格", "特点" to "特點",
        "特色" to "特色", "优势" to "優勢", "劣势" to "劣勢", "优点" to "優點",
        "缺点" to "缺點", "长处" to "長處", "短处" to "短處", "强项" to "強項",
        "弱项" to "弱項", "擅长" to "擅長", "精通" to "精通", "熟悉" to "熟悉",
        "了解" to "了解", "认识" to "認識", "理解" to "理解", "掌握" to "掌握",
        "学习" to "學習", "练习" to "練習", "训练" to "訓練", "培养" to "培養",
        "教育" to "教育", "指导" to "指導", "辅导" to "輔導", "教导" to "教導",
        "启发" to "啟發", "引导" to "引導", "带领" to "帶領", "跟随" to "跟隨",
        "模仿" to "模仿", "创新" to "創新", "创造" to "創造", "发明" to "發明",
        "发现" to "發現", "探索" to "探索", "研究" to "研究", "调查" to "調查",
        "分析" to "分析", "总结" to "總結", "归纳" to "歸納", "演绎" to "演繹",
        "推理" to "推理", "判断" to "判斷", "决策" to "決策", "执行" to "執行",
        "管理" to "管理", "组织" to "組織", "协调" to "協調", "沟通" to "溝通",
        "交流" to "交流", "讨论" to "討論", "辩论" to "辯論", "协商" to "協商",
        "谈判" to "談判", "调解" to "調解", "仲裁" to "仲裁", "裁决" to "裁決",
        "审判" to "審判", "判决" to "判決", "处罚" to "處罰", "奖励" to "獎勵",
        "惩罚" to "懲罰", "表彰" to "表彰", "荣誉" to "榮譽", "称号" to "稱號",
        "奖项" to "獎項", "奖金" to "獎金", "奖品" to "獎品", "礼物" to "禮物",
        "纪念品" to "紀念品", "收藏品" to "收藏品", "艺术品" to "藝術品",
        "古董" to "古董", "珠宝" to "珠寶", "首饰" to "首飾", "手表" to "手錶",
        "服装" to "服裝", "时尚" to "時尚", "潮流" to "潮流", "风格" to "風格",
        "设计" to "設計", "品牌" to "品牌", "商标" to "商標", "专利" to "專利",
        "版权" to "版權", "知识产权" to "知識產權", "所有权" to "所有權",
        "使用权" to "使用權", "经营权" to "經營權", "管理权" to "管理權",
        "决策权" to "決策權", "发言权" to "發言權", "投票权" to "投票權",
        "选举权" to "選舉權", "被选举权" to "被選舉權", "公民权" to "公民權",
        "人权" to "人權", "自由权" to "自由權", "平等权" to "平等權",
        "生存权" to "生存權", "发展权" to "發展權", "幸福权" to "幸福權"
    )

    // 繁简转换映射表（反向）
    private val traditionalToSimplified = simplifiedToTraditional.entries.associate { (k, v) -> v to k }

    /**
     * 简体转繁体
     * @param text 简体文本
     * @return 繁体文本
     */
    fun simplifiedToTraditional(text: String): String {
        if (text.isEmpty()) return text
        
        var result = text
        
        // 先替换词组
        for ((simplified, traditional) in simplifiedToTraditional) {
            if (simplified.length > 1) {
                result = result.replace(simplified, traditional)
            }
        }
        
        // 再替换单字
        val chars = result.toCharArray()
        for (i in chars.indices) {
            val char = chars[i].toString()
            if (simplifiedToTraditional.containsKey(char)) {
                chars[i] = simplifiedToTraditional[char]!!.first()
            }
        }
        
        return String(chars)
    }

    /**
     * 繁体转简体
     * @param text 繁体文本
     * @return 简体文本
     */
    fun traditionalToSimplified(text: String): String {
        if (text.isEmpty()) return text
        
        var result = text
        
        // 先替换词组
        for ((traditional, simplified) in traditionalToSimplified) {
            if (traditional.length > 1) {
                result = result.replace(traditional, simplified)
            }
        }
        
        // 再替换单字
        val chars = result.toCharArray()
        for (i in chars.indices) {
            val char = chars[i].toString()
            if (traditionalToSimplified.containsKey(char)) {
                chars[i] = traditionalToSimplified[char]!!.first()
            }
        }
        
        return String(chars)
    }

    /**
     * 判断是否包含中文字符
     * @param text 文本
     * @return 是否包含中文
     */
    fun containsChinese(text: String): Boolean {
        val chineseRegex = Regex("[\\u4e00-\\u9fff]")
        return chineseRegex.containsMatchIn(text)
    }

    /**
     * 翻译歌词行
     * @param lines 歌词行列表
     * @param engine 翻译引擎
     * @return 翻译后的歌词行列表
     */
    fun translateLyrics(lines: List<LyricText>, engine: TranslationEngine = TranslationEngine.NONE): List<LyricText> {
        if (lines.isEmpty()) return lines
        
        return when (engine) {
            TranslationEngine.NONE -> lines.map { line ->
                LyricText(
                    text = line.text,
                    trText = line.trText ?: "",
                    words = line.words,
                    startTime = line.startTime,
                    duration = line.duration,
                    hasWordByWord = line.hasWordByWord
                )
            }
            TranslationEngine.OPENCC -> translateLinesWithOpenCC(lines)
        }
    }

    /**
     * 使用OpenCC翻译歌词行（简繁转换）
     * @param lines 歌词行列表
     * @return 翻译后的歌词行列表
     */
    private fun translateLinesWithOpenCC(lines: List<LyricText>): List<LyricText> {
        return lines.map { line ->
            val hasTranslation = !line.trText.isNullOrEmpty() && line.trText.trim().isNotEmpty()
            
            val sourceText = if (hasTranslation) line.trText!!.trim() else line.text.trim()
            val targetText = if (sourceText.isNotEmpty() && containsChinese(sourceText)) {
                simplifiedToTraditional(sourceText)
            } else {
                ""
            }
            
            LyricText(
                text = line.text,
                trText = if (hasTranslation) targetText else line.trText ?: "",
                words = line.words,
                startTime = line.startTime,
                duration = line.duration,
                hasWordByWord = line.hasWordByWord
            )
        }
    }

    /**
     * 翻译单行歌词
     * @param line 歌词行
     * @param engine 翻译引擎
     * @return 翻译后的歌词行
     */
    fun translateLyricLine(line: LyricText, engine: TranslationEngine = TranslationEngine.NONE): LyricText {
        return when (engine) {
            TranslationEngine.NONE -> line
            TranslationEngine.OPENCC -> {
                val hasTranslation = !line.trText.isNullOrEmpty() && line.trText.trim().isNotEmpty()
                
                val sourceText = if (hasTranslation) line.trText!!.trim() else line.text.trim()
                val targetText = if (sourceText.isNotEmpty() && containsChinese(sourceText)) {
                    simplifiedToTraditional(sourceText)
                } else {
                    sourceText
                }
                
                LyricText(
                    text = line.text,
                    trText = targetText,
                    words = line.words,
                    startTime = line.startTime,
                    duration = line.duration,
                    hasWordByWord = line.hasWordByWord
                )
            }
        }
    }

    /**
     * 翻译文本
     * @param text 文本
     * @param engine 翻译引擎
     * @return 翻译后的文本
     */
    fun translateText(text: String, engine: TranslationEngine = TranslationEngine.NONE): String {
        if (text.isEmpty()) return text
        
        return when (engine) {
            TranslationEngine.NONE -> text
            TranslationEngine.OPENCC -> {
                if (containsChinese(text)) {
                    simplifiedToTraditional(text)
                } else {
                    text
                }
            }
        }
    }

    /**
     * 合并歌词和翻译
     * @param originalLyric 原歌词
     * @param translatedLyric 翻译歌词
     * @return 合并后的歌词行列表
     */
    fun mergeLyricsWithTranslation(
        originalLyric: List<LyricText>,
        translatedLyric: List<LyricText>
    ): List<LyricText> {
        if (originalLyric.isEmpty()) return emptyList()
        if (translatedLyric.isEmpty()) return originalLyric
        
        // 创建时间戳到翻译的映射
        val translationMap = translatedLyric.associateBy { it.startTime }
        
        return originalLyric.map { original ->
            val translation = translationMap[original.startTime]
            
            LyricText(
                text = original.text,
                trText = translation?.text ?: original.trText ?: "",
                words = original.words,
                startTime = original.startTime,
                duration = original.duration,
                hasWordByWord = original.hasWordByWord
            )
        }
    }

    /**
     * 检测文本是简体还是繁体
     * @param text 文本
     * @return 文本类型（简体、繁体或混合）
     */
    fun detectTextType(text: String): TextType {
        if (text.isEmpty()) return TextType.UNKNOWN
        
        val simplifiedCount = simplifiedToTraditional.keys.count { text.contains(it) }
        val traditionalCount = traditionalToSimplified.keys.count { text.contains(it) }
        
        return when {
            simplifiedCount > traditionalCount * 2 -> TextType.SIMPLIFIED
            traditionalCount > simplifiedCount * 2 -> TextType.TRADITIONAL
            simplifiedCount > 0 || traditionalCount > 0 -> TextType.MIXED
            else -> TextType.UNKNOWN
        }
    }

    /**
     * 文本类型
     */
    enum class TextType {
        SIMPLIFIED,  // 简体
        TRADITIONAL, // 繁体
        MIXED,       // 混合
        UNKNOWN      // 未知
    }

    /**
     * 自动转换文本（根据目标类型）
     * @param text 文本
     * @param targetType 目标类型
     * @return 转换后的文本
     */
    fun autoConvertText(text: String, targetType: TextType): String {
        if (text.isEmpty()) return text
        
        val currentType = detectTextType(text)
        
        return when {
            currentType == targetType -> text
            targetType == TextType.TRADITIONAL && currentType == TextType.SIMPLIFIED -> simplifiedToTraditional(text)
            targetType == TextType.SIMPLIFIED && currentType == TextType.TRADITIONAL -> traditionalToSimplified(text)
            else -> text
        }
    }

    /**
     * 批量翻译文本列表
     * @param texts 文本列表
     * @param engine 翻译引擎
     * @return 翻译后的文本列表
     */
    fun translateTextList(texts: List<String>, engine: TranslationEngine = TranslationEngine.NONE): List<String> {
        return texts.map { translateText(it, engine) }
    }

    /**
     * 获取翻译引擎名称
     * @param engine 翻译引擎
     * @return 引擎名称
     */
    fun getEngineName(engine: TranslationEngine): String {
        return when (engine) {
            TranslationEngine.NONE -> "不翻译"
            TranslationEngine.OPENCC -> "简繁转换"
        }
    }

    /**
     * 获取可用的翻译引擎列表
     * @return 翻译引擎列表
     */
    fun getAvailableEngines(): List<TranslationEngine> {
        return TranslationEngine.values().toList()
    }

    /**
     * 判断翻译引擎是否可用
     * @param engine 翻译引擎
     * @return 是否可用
     */
    fun isEngineAvailable(engine: TranslationEngine): Boolean {
        return when (engine) {
            TranslationEngine.NONE -> true
            TranslationEngine.OPENCC -> true
        }
    }
}