# -*- coding: utf-8 -*-
"""生成《软件需求分析报告》Word 文档（课程智慧教学平台）。
依据：03-文档/_素材与事实.md、01-源代码/backend/src/main/resources/schema.sql、
2026专业实践内容要求New0910.docx。内容仅描述已实现功能，不编造。
"""
import re
from docx import Document
from docx.shared import Pt, Cm, RGBColor
from docx.enum.text import WD_ALIGN_PARAGRAPH
from docx.enum.table import WD_TABLE_ALIGNMENT, WD_ALIGN_VERTICAL
from docx.oxml.ns import qn
from docx.oxml import OxmlElement

OUT = r'D:\111专业实践\03-文档\软件需求分析报告.docx'
doc = Document()

# ---------------- 页面设置 ----------------
sec = doc.sections[0]
sec.page_width = Cm(21.0)
sec.page_height = Cm(29.7)
sec.top_margin = Cm(2.54)
sec.bottom_margin = Cm(2.54)
sec.left_margin = Cm(3.17)
sec.right_margin = Cm(3.17)
sec.different_first_page_header_footer = True  # 封面不显示页码

# ---------------- 工具函数 ----------------
def set_run(run, cn='宋体', size=12, bold=False):
    """设置 run 字体：西文 Times New Roman，中文由 w:eastAsia 指定。"""
    run.font.name = 'Times New Roman'
    run.font.size = Pt(size)
    run.font.bold = bold
    run.font.color.rgb = RGBColor(0, 0, 0)
    rPr = run._element.get_or_add_rPr()
    rFonts = rPr.find(qn('w:rFonts'))
    if rFonts is None:
        rFonts = OxmlElement('w:rFonts')
        rPr.append(rFonts)
    rFonts.set(qn('w:ascii'), 'Times New Roman')
    rFonts.set(qn('w:hAnsi'), 'Times New Roman')
    rFonts.set(qn('w:eastAsia'), cn)


def set_style_cn(style, cn, size, bold=False):
    """在样式级设置中西文字体（标题样式、Normal 样式）。"""
    style.font.name = 'Times New Roman'
    style.font.size = Pt(size)
    style.font.bold = bold
    style.font.color.rgb = RGBColor(0, 0, 0)
    rPr = style.element.get_or_add_rPr()
    rFonts = rPr.find(qn('w:rFonts'))
    if rFonts is None:
        rFonts = OxmlElement('w:rFonts')
        rPr.append(rFonts)
    rFonts.set(qn('w:ascii'), 'Times New Roman')
    rFonts.set(qn('w:hAnsi'), 'Times New Roman')
    rFonts.set(qn('w:eastAsia'), cn)


# Normal 样式：宋体 小四
set_style_cn(doc.styles['Normal'], '宋体', 12)

# 标题样式：一级二号居中、二级四号、三级小四加粗（黑体）
H_FONT = {1: 22, 2: 14, 3: 12}
for lvl, size in H_FONT.items():
    set_style_cn(doc.styles['Heading %d' % lvl], '黑体', size, bold=(lvl == 3))


def add_para(text='', cn='宋体', size=12, bold=False, align=None, indent=True,
             line=1.5, before=0, after=0):
    p = doc.add_paragraph()
    pf = p.paragraph_format
    pf.line_spacing = line
    pf.space_before = Pt(before)
    pf.space_after = Pt(after)
    if align is not None:
        p.alignment = align
    if indent and text:
        pf.first_line_indent = Pt(size * 2)
    if text:
        r = p.add_run(text)
        set_run(r, cn, size, bold)
    return p


def add_h(text, level, page_break=False):
    p = doc.add_heading('', level=level)
    pf = p.paragraph_format
    pf.line_spacing = 1.5
    pf.page_break_before = page_break
    if level == 1:
        p.alignment = WD_ALIGN_PARAGRAPH.CENTER
        pf.space_before = Pt(24)
        pf.space_after = Pt(12)
    elif level == 2:
        pf.space_before = Pt(13)
        pf.space_after = Pt(6)
    else:
        pf.space_before = Pt(10)
        pf.space_after = Pt(4)
    r = p.add_run(text)
    set_run(r, '黑体', H_FONT[level], bold=(level == 3))
    return p


def add_lead(label, text):
    """黑体小标题引导 + 宋体正文，如“核心页面：……”。"""
    p = doc.add_paragraph()
    pf = p.paragraph_format
    pf.line_spacing = 1.5
    pf.first_line_indent = Pt(24)
    r1 = p.add_run(label)
    set_run(r1, '黑体', 12)
    r2 = p.add_run(text)
    set_run(r2, '宋体', 12)
    return p


def shade_cell(cell, fill='D9D9D9'):
    tcPr = cell._tc.get_or_add_tcPr()
    shd = OxmlElement('w:shd')
    shd.set(qn('w:val'), 'clear')
    shd.set(qn('w:color'), 'auto')
    shd.set(qn('w:fill'), fill)
    tcPr.append(shd)


def add_table(rows, widths, header=True, size=10.5, center_cols=()):
    t = doc.add_table(rows=len(rows), cols=len(rows[0]))
    t.style = 'Table Grid'
    t.alignment = WD_TABLE_ALIGNMENT.CENTER
    t.autofit = False
    tblPr = t._tbl.tblPr
    layout = OxmlElement('w:tblLayout')
    layout.set(qn('w:type'), 'fixed')
    tblPr.append(layout)
    for i, row in enumerate(rows):
        for j, text in enumerate(row):
            cell = t.cell(i, j)
            cell.width = Cm(widths[j])
            cell.vertical_alignment = WD_ALIGN_VERTICAL.CENTER
            p = cell.paragraphs[0]
            pf = p.paragraph_format
            pf.line_spacing = 1.15
            pf.space_before = Pt(2)
            pf.space_after = Pt(2)
            is_header = header and i == 0
            if is_header:
                p.alignment = WD_ALIGN_PARAGRAPH.CENTER
                shade_cell(cell)
            elif j in center_cols:
                p.alignment = WD_ALIGN_PARAGRAPH.CENTER
            lines = str(text).split('\n')
            for k, line in enumerate(lines):
                r = p.add_run()
                if k > 0:
                    r.add_break()
                r.add_text(line)
                set_run(r, '黑体' if is_header else '宋体', size, bold=is_header)
    return t


def add_caption(text):
    return add_para(text, cn='黑体', size=10.5,
                    align=WD_ALIGN_PARAGRAPH.CENTER, indent=False, line=1.15, after=3)


# ---------------- 页脚页码 ----------------
footer_p = sec.footer.paragraphs[0]
footer_p.alignment = WD_ALIGN_PARAGRAPH.CENTER
frun = footer_p.add_run()
f1 = OxmlElement('w:fldChar'); f1.set(qn('w:fldCharType'), 'begin')
instr = OxmlElement('w:instrText'); instr.set(qn('xml:space'), 'preserve'); instr.text = ' PAGE '
f2 = OxmlElement('w:fldChar'); f2.set(qn('w:fldCharType'), 'end')
frun._r.append(f1); frun._r.append(instr); frun._r.append(f2)
set_run(frun, '宋体', 9)

# ---------------- 封面 ----------------
for _ in range(3):
    add_para('', indent=False)
add_para('计算机专业实践', cn='黑体', size=16,
         align=WD_ALIGN_PARAGRAPH.CENTER, indent=False, after=6)
add_para('', indent=False)
add_para('课程智慧教学平台', cn='黑体', size=26,
         align=WD_ALIGN_PARAGRAPH.CENTER, indent=False, after=14)
add_para('软件需求分析报告', cn='黑体', size=22,
         align=WD_ALIGN_PARAGRAPH.CENTER, indent=False, after=10)
add_para('（2026专业实践课程设计）', cn='宋体', size=14,
         align=WD_ALIGN_PARAGRAPH.CENTER, indent=False)
for _ in range(7):
    add_para('', indent=False)
add_para('2026年12月', cn='黑体', size=16,
         align=WD_ALIGN_PARAGRAPH.CENTER, indent=False)

# ================= 1 引言 =================
add_h('1 引言', 1, page_break=True)

add_h('1.1 编写目的', 2)
add_para('本报告是"课程智慧教学平台"（2026专业实践课程设计）的软件需求分析报告。编写目的如下：')
add_para('（1）依据《2026专业实践内容要求（0910版）》梳理平台的功能需求，明确九大功能模块及其功能细节，作为后续设计与实现的功能基线；')
add_para('（2）以用例方式描述关键业务流程，统一小组全体成员对需求的理解；')
add_para('（3）明确非功能需求、数据需求与运行环境要求，为数据库设计、系统部署与测试验收提供依据；')
add_para('（4）作为课程设计评审与答辩的支撑文档，供指导教师与评审教师审阅。')

add_h('1.2 项目背景', 2)
add_para('随着高校信息化建设的不断深入，课程教学的组织与管理正逐步向线上迁移，但作业布置与批改、题库建设与考试组织、课后答疑、编程实验评测等环节仍较多依赖人工，效率有待提升；课程知识之间的关联关系也难以直观呈现。为此，本课程实践要求设计并实现"课程智慧教学平台"，面向管理员、教师、学生三类用户，覆盖用户管理、课程管理、班级管理、作业管理（辅以AI助教）、题型和题库管理、考试管理等必做功能，并提供课程知识图谱、实验在线评测等智能功能。')
add_para('平台采用前后端分离架构：前端基于 Vue 3 + Vite 5 + Element Plus 构建单页应用，后端基于 Spring Boot 2.7.18 + MyBatis-Plus 提供 REST 接口，数据存储采用 MySQL 5.7；身份认证采用 JWT 令牌与 BCrypt 密码加密，并通过拦截器与 @RequireRole 注解实现角色权限控制；AI 助教采用内置规则引擎，可配置 DeepSeek 等 OpenAI 兼容大模型增强问答能力；实验评测基于 JDK JavaCompiler 编译与独立进程运行实现。目前九大模块均已开发完成，功能测试与单端口部署验证均已通过。')

add_h('1.3 参考资料', 2)
add_para('[1] 计算机专业实践课程组.《2026专业实践内容要求（0910版）》.', indent=False)
add_para('[2] 课程智慧教学平台数据库结构设计（backend/src/main/resources/schema.sql）.', indent=False)
add_para('[3] 课程智慧教学平台项目源代码（01-源代码）.', indent=False)
add_para('[4] GB/T 8567-2006《计算机软件文档编制规范》.', indent=False)

add_h('1.4 术语说明', 2)
add_para('本报告使用的术语及其含义如表1-1所示。')
add_caption('表1-1 术语说明表')
add_table([
    ('术语', '说明'),
    ('ADMIN', '管理员角色标识，平台管理用户，负责用户管理、数据看板等。'),
    ('TEACHER', '教师角色标识，负责课程、班级、题库、作业、考试、实验与知识图谱建设及批改。'),
    ('STUDENT', '学生角色标识，参与课程学习、作业、考试、实验练习与AI答疑。'),
    ('JWT', 'JSON Web Token，无状态身份令牌，作为平台接口的鉴权凭证。'),
    ('BCrypt', '密码哈希算法，用于用户密码的加密存储。'),
    ('@RequireRole', '后端自定义注解，用于声明接口所需角色并完成权限校验。'),
    ('REST接口', '表述性状态转移风格接口；平台接口统一以 /api 为前缀，采用JSON交互。'),
    ('知识点', '知识图谱的最小知识单元，可被题目、作业、实验关联。'),
    ('测试用例', '实验评测中定义的输入输出对，存储格式为 [{input, expected}]。'),
    ('规则引擎', 'AI助教内置的离线问答引擎，可进行知识点讲解并检索题目。'),
    ('客观题', '单选、判断、填空等可由系统自动判分的题目。'),
    ('主观题', '简答、编程等需教师人工批改的题目。'),
    ('力导向图', 'ECharts提供的网络布局算法，用于绘制知识图谱。'),
], [3.6, 11.0])

# ================= 2 任务概述 =================
add_h('2 任务概述', 1)

add_h('2.1 课程实践要求', 2)
add_para('依据《2026专业实践内容要求（0910版）》，课程智慧教学平台具有管理员、教师、学生三种用户角色，包含六项必做功能——用户管理、课程管理、班级管理、作业管理（辅以AI助教）、题型和题库管理、考试管理，以及两项智能功能——课程知识图谱、实验在线评测。课程要求各小组在给定功能基础上进行扩展设计并实现：每个模块均需提供相应的核心页面，并满足批量建立学生、富文本编辑、状态筛选、自动判分、代码评测等具体功能细节。课程按小组完成，每组5～6人，最终需提交源代码、数据库脚本与全套文档，并参加集中答辩。本平台在满足上述要求的基础上，进一步实现了AI多会话管理、作业一键AI解析、实验自动评测等扩展功能。')

add_h('2.2 小组分工原则', 2)
add_para('小组按模块划分开发任务，遵循以下分工原则：')
add_para('（1）模块化分工：每位成员负责1～2个模块，完整承担所负责模块的页面开发、接口开发与自测工作；')
add_para('（2）前后端协作：前端页面与后端接口并行开发，接口遵循统一的REST规范进行前后端联调；')
add_para('（3）统一规范：统一接口响应结构、统一数据模型（schema.sql）与代码风格，避免集成冲突；')
add_para('（4）集成与测试：安排专人负责数据库初始化、演示数据准备、整体集成部署与回归测试；')
add_para('（5）文档并行：需求分析、设计、测试等文档随开发进度同步编写，保证文档与实现一致。')

add_h('2.3 开发周期', 2)
add_para('项目开发周期为2026年9月至2027年1月：第1周完成需求分析，第17～18周集中开发并参加答辩。各阶段安排如表2-1所示。')
add_caption('表2-1 开发周期与阶段安排表')
add_table([
    ('阶段', '时间', '主要工作'),
    ('需求分析', '2026年9月（第1周）', '研读课程要求，调研教学场景，整理并编写需求分析报告'),
    ('设计', '2026年9月—10月', '系统架构设计、数据库设计、接口设计'),
    ('编码实现', '2026年10月—12月', '九大模块前后端开发、模块自测与前后端联调'),
    ('集中开发与测试', '2026年12月—2027年1月（第17～18周）', '集中开发、整体测试、部署验证、文档整理'),
    ('验收与答辩', '2027年1月', '系统演示、答辩评审、材料归档'),
], [3.4, 4.6, 6.6], center_cols=(1,))

# ================= 3 需求分析 =================
add_h('3 需求分析', 1)

add_h('3.1 角色与权限分析', 2)
add_para('平台面向管理员、教师、学生三类角色，角色职责与权限范围如表3-1所示。系统通过JWT令牌识别登录用户身份，通过AuthInterceptor拦截 /api/** 全部接口并注入用户上下文，通过@RequireRole注解完成接口级角色校验：未登录访问返回401，无权限访问返回403。前端同时按角色渲染侧边菜单，实现界面级与服务端级的双重权限控制。')
add_caption('表3-1 角色与权限分析表')
add_table([
    ('角色', '标识', '主要职责', '权限范围'),
    ('管理员', 'ADMIN', '平台运营与账号管理', '用户管理（新增教师、禁用/启用账号、重置密码）、用户列表、数据看板'),
    ('教师', 'TEACHER', '教学组织与资源建设', '课程、班级与学生、题型与题库、作业、考试、知识图谱、实验的创建与管理；作业与试卷批改；教学工作台统计'),
    ('学生', 'STUDENT', '学习活动参与', '我的课程、我的作业（提交与查分）、我的考试（答题与成绩）、AI助教、知识图谱（只读）、实验练习、个人中心'),
], [1.8, 2.2, 3.6, 7.0], center_cols=(0, 1))

add_h('3.2 功能需求', 2)
add_para('依据课程要求并经过扩展设计，平台功能划分为九大模块，各模块均已实现。模块概览如表3-2所示，随后分小节描述各模块的核心页面与功能细节。')
add_caption('表3-2 九大功能模块概览表')
add_table([
    ('序号', '模块', '主要服务角色', '功能概要'),
    ('1', '用户管理', '管理员/教师/学生', '登录注册、教师账号管理、批量导入学生、个人信息与修改密码'),
    ('2', '课程管理', '教师/学生', '课程增删改查、富文本课程介绍、关联班级、开课/结课状态'),
    ('3', '班级和学生管理', '教师', '班级按年级分组管理、学生名单维护与批量导入'),
    ('4', '作业管理', '教师/学生', '作业布置与提交、状态自动计算、教师批改与评语'),
    ('5', '课程AI助教', '学生', '多会话问答、知识点讲解、作业一键AI解析'),
    ('6', '题型和题库管理', '教师', '题型维护、五种题型题目管理、批量删除、关联知识点'),
    ('7', '考试管理', '教师/学生', '选题组卷、在线考试、客观题自动判分、成绩分析'),
    ('8', '课程知识图谱', '教师/学生', '章节/知识点管理、力导向图谱、题目/作业/实验关联'),
    ('9', '实验和执行评测管理', '教师/学生', '实验发布、在线编程、自动编译运行与逐用例评测'),
], [1.2, 3.0, 2.8, 7.6], center_cols=(0, 2))

add_h('3.2.1 用户管理', 3)
add_lead('核心页面：', '登录页（分角色登录）、教师注册页、用户列表页、个人信息页、修改密码页。')
add_para('（1）分角色登录：管理员、教师、学生使用统一登录页，系统按角色展示对应的侧边菜单与工作台；登录页提供演示账号提示。')
add_para('（2）教师注册：教师可自助注册账号，注册成功后即可使用教师端功能。')
add_para('（3）教师账号管理：管理员可新增教师账号，可禁用/启用教师账号，并可为教师重置密码。')
add_para('（4）批量建立学生账号：教师选择课程与班级导入学生名单时，系统按学号批量创建学生用户（初始密码统一为123456）；同时支持手动按学号添加学生、将学生移出班级。')
add_para('（5）个人信息：所有角色均可查看并维护个人信息，并可修改密码。')

add_h('3.2.2 课程管理', 3)
add_lead('核心页面：', '课程列表页、课程详情页、课程创建/编辑页、课程状态管理页。')
add_para('（1）课程列表：支持按课程名称、编号搜索课程，支持删除课程。')
add_para('（2）课程详情：展示课程介绍（富文本）、课程大纲、授课教师、关联班级，以及历史作业/考试统计。')
add_para('（3）课程创建/编辑：表单维护课程名称、编号、授课教师等信息，课程介绍支持富文本编辑；支持多选关联班级。')
add_para('（4）状态管理：支持开课/结课状态的切换，用于课程的启停管理。')

add_h('3.2.3 班级和学生管理', 3)
add_lead('核心页面：', '班级列表页、班级详情页、班级创建页。')
add_para('（1）班级列表：按年级分组展示班级，显示班级名称、班主任、学生人数、成立时间。')
add_para('（2）班级详情：包含班级基本信息、学生名单、关联课程列表。')
add_para('（3）班级创建：支持选择年级、专业，填写班级名称，关联教师账号（班主任）。')
add_para('（4）学生管理：支持手动添加（输入学号关联学生账号）、移除学生，以及按名单批量导入学生。')

add_h('3.2.4 作业管理', 3)
add_lead('核心页面：', '作业列表页、作业创建页、作业详情/批改页。')
add_para('（1）作业列表：支持按课程、班级、状态（未开始/进行中/已截止）筛选；作业状态不落库，由开始时间与截止时间实时计算；列表显示作业名称、截止时间、已提交/总人数。')
add_para('（2）作业创建：选择关联课程与班级，设置开始时间与截止时间，以富文本编写作业要求，并可关联相关知识点。')
add_para('（3）在线提交：学生在作业进行中提交作业；超过截止时间后系统拒绝提交并标记迟交。')
add_para('（4）批改：教师查看单个学生的提交内容，给出0～100分的评分并填写评语；学生可查看得分与评语。')

add_h('3.2.5 课程AI助教', 3)
add_lead('核心页面：', 'AI会话页面、AI会话历史页面、AI会话菜单。')
add_para('（1）多会话管理：支持会话列表与会话历史查看，消息按会话归档。')
add_para('（2）智能问答：内置规则引擎，支持作业解析、知识点讲解、题目检索；系统可配置OpenAI兼容大模型（如DeepSeek），配置后自动切换为大模型对话。')
add_para('（3）作业一键解析：会话菜单中列出作业列表，点击"AI解析"后，系统自动生成解题思路、涉及知识点与相关练习题，写入当前会话供学生参考。')

add_h('3.2.6 题型和题库管理', 3)
add_lead('核心页面：', '课程题型列表页、题型下属题目列表页、题目添加/编辑页、题目批量操作页。')
add_para('（1）题型管理：按课程维护题型，题型列表显示各题型题目数；支持题型增删改，存在题目时禁止删除题型。')
add_para('（2）题目管理：支持单选、判断、填空、简答、编程五种题型；录入题干、选项（客观题）、答案、解析，并标记难度（1简单/2中等/3困难）。')
add_para('（3）批量操作：支持题目的批量删除。')
add_para('（4）知识点关联：题目可关联课程知识点，为知识图谱与组卷提供支撑。')

add_h('3.2.7 考试管理', 3)
add_lead('核心页面：', '考试列表页、考试创建页、考试详情页（设置/组卷/记录/成绩分析）、在线答题页、考试结果页。')
add_para('（1）考试列表：按课程、状态（未开始/进行中/已结束，按起止时间实时计算）筛选，显示考试名称、时长、开始时间、关联班级。')
add_para('（2）考试创建：设置考试名称、时长、开始/结束时间，关联课程与班级，并从题库选题组卷（按题型选择题目并设置每题分值）。')
add_para('（3）在线答题：学生答题界面带倒计时，到时自动交卷；交卷后客观题由系统自动判分。')
add_para('（4）主观题批改：教师对简答、编程等主观题逐题打分，系统汇总最终成绩。')
add_para('（5）成绩与结果分析：展示学生成绩，统计平均分、最高分、最低分、分数段分布图以及每题正确率。')

add_h('3.2.8 课程知识图谱', 3)
add_lead('核心页面：', '知识图谱页（图谱/章节/知识点三个标签页）、章节与知识点编辑页、知识点搜索页。')
add_para('（1）章节/知识点管理：按课程维护章节与知识点两级结构，支持增删改查、排序与搜索。')
add_para('（2）图谱可视化：使用ECharts力导向图展示章节-知识点层级关系与知识点共现关联。')
add_para('（3）资源关联：在题目、作业、实验的编辑页可关联知识点；在作业/实验查看页展示其所涉及的知识点；点击图谱节点可查看关联资源。')
add_para('（4）权限控制：教师可维护图谱，学生只读查看。')

add_h('3.2.9 实验和执行评测管理', 3)
add_lead('核心页面：', '实验列表页、实验创建页、实验详情页、实验代码输入页、实验执行页、实验评测结果页。')
add_para('（1）实验创建：教师发布实验，包含富文本要求、模板代码、测试用例（JSON格式 [{input, expected}]）、运行时限，并可关联知识点。')
add_para('（2）在线编程：学生查看实验详情与模板代码，在线编写Java代码。')
add_para('（3）自动评测：服务端使用JDK JavaCompiler编译代码，并在独立进程中运行（默认时限5秒、内存128MB），将程序输出与测试用例逐组比对。')
add_para('（4）评测结果：结果页展示每组测试的输入、期望输出、实际输出、耗时与通过状态；编译失败时展示编译错误信息（状态COMPILE_ERROR）。')
add_para('（5）提交记录：系统记录学生每次提交的代码、评测结果与得分（状态为PASS/FAIL/COMPILE_ERROR/RUNTIME_ERROR之一）；教师可查看全部学生的提交记录。')

add_h('3.3 用例描述', 2)
add_para('为明确平台关键业务的参与者、前置条件与操作流程，本节给出七个关键用例的用例描述，覆盖学生账号建立、作业布置与批改、在线考试、AI作业解析与实验评测等核心业务场景。')

USE_CASES = [
    ('UC-01', '教师批量导入学生', [
        ('用例名', '教师批量导入学生'),
        ('参与者', '教师（TEACHER）'),
        ('前置条件', '教师已登录系统；目标课程与班级已创建；已准备好包含学号、姓名的学生名单文件。'),
        ('基本流程', '1.教师进入"班级详情"页面的学生管理区域，点击"批量导入"；\n2.选择目标课程与班级，上传学生名单文件；\n3.系统解析名单，按学号批量创建学生账号（初始密码统一为123456）；\n4.系统将新学生加入所选班级，并返回导入结果（成功与失败名单）；\n5.教师确认导入结果，班级学生人数随之更新。'),
        ('后置条件', '名单内学生账号创建成功并加入班级，学生可使用学号与初始密码登录；班级学生人数更新。'),
    ]),
    ('UC-02', '教师布置作业', [
        ('用例名', '教师布置作业'),
        ('参与者', '教师（TEACHER）'),
        ('前置条件', '教师已登录系统；课程与班级已创建且已关联。'),
        ('基本流程', '1.教师进入作业管理，点击"创建作业"；\n2.选择关联课程与班级，填写作业标题；\n3.设置开始时间与截止时间，使用富文本编辑器编写作业要求；\n4.勾选关联的相关知识点（可选）；\n5.提交保存，作业发布至对应班级。'),
        ('后置条件', '作业创建成功，出现在对应班级学生的"我的作业"列表中；作业状态按开始/截止时间自动显示为未开始、进行中或已截止。'),
    ]),
    ('UC-03', '学生提交作业', [
        ('用例名', '学生提交作业'),
        ('参与者', '学生（STUDENT）'),
        ('前置条件', '学生已登录且属于作业关联班级；作业处于"进行中"状态。'),
        ('基本流程', '1.学生打开"我的作业"，进入目标作业详情；\n2.填写并编辑作业提交内容；\n3.点击提交，系统记录提交时间；\n4.教师批改后，学生查看得分与评语。'),
        ('后置条件', '系统生成作业提交记录，列表已提交人数加1；若提交时已超过截止时间，系统拒绝提交并标记迟交。'),
    ]),
    ('UC-04', '学生在线考试', [
        ('用例名', '学生在线考试'),
        ('参与者', '学生（STUDENT）'),
        ('前置条件', '学生已登录且属于考试关联班级；考试处于"进行中"状态且该生尚未交卷。'),
        ('基本流程', '1.学生从"我的考试"进入考试，系统记录开始时间并启动倒计时；\n2.学生逐题作答，可自由切换题目；\n3.学生主动交卷，或倒计时结束系统自动交卷；\n4.系统保存答卷（JSON），并对客观题自动判分；\n5.教师批改主观题后，学生查看最终成绩与答卷详情。'),
        ('后置条件', '生成考试记录，状态由IN_PROGRESS转为SUBMITTED，批改完成后转为GRADED；客观题得分自动生成，最终得分汇总后可进入成绩分析统计。'),
    ]),
    ('UC-05', '学生使用AI助教解析作业', [
        ('用例名', '学生使用AI助教解析作业'),
        ('参与者', '学生（STUDENT）'),
        ('前置条件', '学生已登录系统；课程中已布置作业。'),
        ('基本流程', '1.学生进入AI助教，新建或选择历史会话；\n2.在会话菜单中选择某门课程作业，点击"AI解析"；\n3.系统读取作业要求与相关知识点，自动生成解题思路、涉及知识点与相关练习题；\n4.解析内容写入当前会话，学生可继续追问；\n5.学生也可直接提问，规则引擎返回知识点讲解或相关题目。'),
        ('后置条件', '生成或更新AI会话与消息记录；学生获得作业解析及配套学习资源。'),
    ]),
    ('UC-06', '学生实验评测', [
        ('用例名', '学生实验评测'),
        ('参与者', '学生（STUDENT）'),
        ('前置条件', '学生已登录系统；教师已发布实验（含测试用例与运行时限）。'),
        ('基本流程', '1.学生打开实验详情，阅读实验要求与模板代码；\n2.在代码编辑区编写Java代码；\n3.点击提交评测，服务端使用JavaCompiler编译代码；\n4.编译通过后在独立进程中运行程序，逐组与测试用例比对输入输出；\n5.学生查看评测结果（每组输入/期望输出/实际输出/耗时/通过状态），编译失败时查看编译错误信息；\n6.学生可修改代码后重新提交。'),
        ('后置条件', '生成实验提交记录，状态为PASS/FAIL/COMPILE_ERROR/RUNTIME_ERROR之一并记录得分；教师可在实验详情查看全部提交。'),
    ]),
    ('UC-07', '教师批改作业', [
        ('用例名', '教师批改作业'),
        ('参与者', '教师（TEACHER）'),
        ('前置条件', '教师已登录系统；学生已提交作业。'),
        ('基本流程', '1.教师打开作业详情/批改页，查看已提交人数与提交列表；\n2.选择某位学生的提交记录，查看提交内容；\n3.给出0～100分的评分并填写评语；\n4.保存批改，系统记录批改时间。'),
        ('后置条件', '提交记录更新得分与评语；学生端可查看成绩；教学工作台待批改数量减少。'),
    ]),
]
for idx, (code, name, rows) in enumerate(USE_CASES):
    add_h('3.3.%d %s %s' % (idx + 1, code, name), 3)
    add_caption('表3-%d %s %s用例表' % (idx + 3, code, name))
    add_table([('项目', '内容')] + rows, [2.8, 11.8], size=10.5, center_cols=(0,))

# ================= 4 非功能需求 =================
add_h('4 非功能需求', 1)

add_h('4.1 性能需求', 2)
add_para('（1）常规页面与列表接口在网络正常时应快速响应，页面交互流畅；')
add_para('（2）前端采用Vite生产构建，构建产物按模块组织，保证首屏加载与页面切换性能；')
add_para('（3）实验评测在独立进程中运行，默认时限5秒、内存上限128MB，超时或超内存即终止进程，避免异常程序拖垮服务；')
add_para('（4）数据库为常用查询字段（课程、班级、学生、会话等）建立索引，列表查询基于MyBatis-Plus实现；')
add_para('（5）系统以单端口方式部署即可运行（打包产物约28MB），支持校内服务器单机部署。')

add_h('4.2 安全性需求', 2)
add_para('（1）身份认证：基于JWT（jjwt）无状态令牌认证，接口采用Bearer Token方式；AuthInterceptor拦截 /api/** 全部接口，解析令牌并注入用户上下文；')
add_para('（2）密码安全：所有密码使用BCrypt算法加密存储，数据库不保存明文；学生初始密码统一为123456，登录后可修改；')
add_para('（3）访问控制：基于@RequireRole注解实现角色权限校验，未登录返回401、无权限返回403；前端按角色渲染菜单，服务端强制校验，形成双重防护；')
add_para('（4）接口规范：统一响应结构 {code, message, data}，参数错误返回400，业务错误返回明确提示；')
add_para('（5）输入安全：对用户输入（包括富文本与代码）进行校验与过滤，防范注入等攻击。')

add_h('4.3 易用性需求', 2)
add_para('（1）界面统一：基于Element Plus组件库开发，页面风格统一、布局一致；')
add_para('（2）角色化导航：登录后按角色展示侧边菜单与工作台，各角色只看到自己权限内的功能；')
add_para('（3）引导与提示：登录页提供演示账号提示，批量导入、创建作业/考试等操作提供明确的操作指引与结果反馈；')
add_para('（4）可视化呈现：知识图谱使用力导向图、成绩分析使用分数段分布柱状图（ECharts），直观展示数据；')
add_para('（5）状态自动计算：作业、考试状态由时间自动计算并以标签展示（未开始/进行中/已截止），减少用户理解成本。')

add_h('4.4 可维护性需求', 2)
add_para('（1）前后端分离：前端Vue 3与后端Spring Boot独立开发部署，接口以 /api 为前缀、按REST风格组织；')
add_para('（2）分层架构：后端采用Controller/Service/Mapper三层结构，基于MyBatis-Plus简化数据访问层；')
add_para('（3）脚本化建库：提供schema.sql数据库脚本，应用启动时自动建库建表；DataInitializer在数据为空时自动写入演示数据，新环境可快速初始化；')
add_para('（4）统一配置：数据库、AI大模型等配置集中于application.yml，可配置DeepSeek等OpenAI兼容大模型接口；')
add_para('（5）开发与部署模式清晰：开发模式前后端分离运行（8080+5173），生产模式使用mvn package打包后以java -jar单端口运行。')

# ================= 5 数据需求 =================
add_h('5 数据需求', 1)

add_h('5.1 数据实体清单', 2)
add_para('平台数据库基于MySQL 5.7设计，采用utf8mb4字符集，共包含20张数据表，实体清单如表5-1所示。')
add_caption('表5-1 数据实体清单表')
add_table([
    ('表名', '中文名', '说明'),
    ('sys_user', '用户表', '存储管理员/教师/学生账号：登录名、BCrypt加密密码、姓名、角色、学号、状态等'),
    ('course', '课程表', '课程基本信息：名称、编号、授课教师、富文本介绍、大纲、开课/结课状态'),
    ('clazz', '班级表', '班级名称、年级、专业、班主任'),
    ('course_class', '课程班级关联表', '课程与班级的多对多关联'),
    ('class_student', '班级学生关联表', '班级与学生的多对多关联'),
    ('question_type', '题型表', '课程下的题型定义（如单选、编程）'),
    ('question', '题目表', '题干、选项JSON、答案、解析、难度，关联课程与题型'),
    ('homework', '作业表', '作业标题、富文本要求、开始/截止时间，关联课程与班级'),
    ('homework_submission', '作业提交表', '学生提交内容、得分（0-100）、评语、提交与批改时间'),
    ('exam', '考试表', '考试名称、时长、起止时间、总分，关联课程'),
    ('exam_class', '考试班级关联表', '考试与班级的多对多关联'),
    ('exam_question', '考试题目表', '考试组卷所选题目及其分值'),
    ('exam_record', '考试记录表', '学生答卷（答案JSON）、客观题得分、最终得分、状态'),
    ('knowledge_chapter', '知识章节表', '课程章节名称、描述、排序'),
    ('knowledge_point', '知识点表', '知识点名称、描述、排序，归属章节'),
    ('point_link', '知识点关联表', '知识点与题目/作业/实验的多态关联（source_type+source_id）'),
    ('experiment', '实验表', '实验要求、模板代码、测试用例JSON、运行时限'),
    ('experiment_submission', '实验提交表', '学生代码、评测结果JSON、得分、状态'),
    ('ai_session', 'AI会话表', '学生AI会话，可关联课程与作业'),
    ('ai_message', 'AI消息表', '会话内的用户/助手消息'),
], [3.6, 3.0, 8.0], center_cols=())

add_h('5.2 关键设计说明', 2)
add_para('（1）用户-班级-课程三层关系通过中间表（course_class、class_student、exam_class）实现多对多关联；')
add_para('（2）作业状态与考试状态不落库，由开始/截止时间实时计算；')
add_para('（3）考试答卷以JSON存储于exam_record.answers，客观题提交时自动判分，主观题由教师逐题打分后汇总final_score；')
add_para('（4）point_link采用source_type+source_id多态关联题目/作业/实验与知识点，支撑知识图谱"关联"功能；')
add_para('（5）实验测试用例以JSON存储（[{input, expected}]），评测结果以JSON存储于experiment_submission.result；')
add_para('（6）AI会话与消息独立成表，支持多会话历史管理。')

# ================= 6 运行环境需求 =================
add_h('6 运行环境需求', 1)

add_h('6.1 软件环境', 2)
add_para('平台的软件环境要求如表6-1所示。')
add_caption('表6-1 软件环境要求表')
add_table([
    ('类别', '软件与版本', '说明'),
    ('服务端操作系统', 'Windows 10/11', '开发、部署与演示环境'),
    ('数据库', 'MySQL 5.7（utf8mb4）', '应用启动时自动建库建表'),
    ('后端运行环境', 'JDK 8', '内置javac，供实验评测编译Java代码'),
    ('后端框架', 'Spring Boot 2.7.18 + MyBatis-Plus 3.5.3.2', '提供REST接口服务'),
    ('前端框架', 'Vue 3 + Vite 5 + Element Plus 2.7 + Pinia + Vue Router 4', '构建单页应用'),
    ('客户端浏览器', 'Chrome/Edge等现代浏览器', '访问前端页面'),
    ('AI大模型服务（可选）', 'OpenAI兼容接口（如DeepSeek）', '用于AI助教增强问答'),
    ('构建与运行', 'Maven、java -jar', '打包后单端口部署'),
], [3.2, 5.6, 5.8])

add_h('6.2 硬件环境', 2)
add_para('平台的硬件环境要求如表6-2所示。')
add_caption('表6-2 硬件环境要求表')
add_table([
    ('类别', '最低配置', '建议配置'),
    ('服务器（兼开发机）', '4核CPU / 8GB内存 / 20GB可用磁盘', '8核CPU / 16GB内存 / SSD 50GB以上'),
    ('客户端', '普通PC，可运行现代浏览器', '任意主流配置'),
    ('网络', '局域网/校园网，客户端可达服务端端口（默认8080）', '千兆校园网'),
], [3.2, 5.7, 5.7])

add_h('6.3 部署与初始化说明', 2)
add_para('平台部署简单：MySQL连接信息配置于backend/src/main/resources/application.yml；应用启动时自动建库并执行schema.sql，用户表为空时DataInitializer自动写入演示数据（管理员、教师账号，40名学生、4个班级、2门课程及题库、作业、考试、实验等）。开发模式使用start-backend.bat（8080端口）与start-frontend.bat（5173端口）分别启动前后端；生产模式使用mvn package打包后以java -jar单端口运行。')

# ---------------- 保存与统计 ----------------
doc.core_properties.title = '课程智慧教学平台——软件需求分析报告'
doc.core_properties.author = '课程智慧教学平台项目组'
doc.core_properties.subject = '计算机专业实践'
doc.save(OUT)

paras = [p for p in doc.paragraphs if p.text.strip()]
text = '\n'.join(p.text for p in doc.paragraphs)
for t in doc.tables:
    for row in t.rows:
        for cell in row.cells:
            text += '\n' + cell.text
han = len(re.findall(r'[\u4e00-\u9fff]', text))
total = len(re.sub(r'\s', '', text))
print('SAVED:', OUT)
print('非空段落数:', len(paras))
print('表格数:', len(doc.tables))
print('汉字数:', han)
print('总字符数(不含空白):', total)
