# -*- coding: utf-8 -*-
"""生成《用户使用手册.docx》"""
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from docx import Document
from docx.enum.text import WD_ALIGN_PARAGRAPH
from gen_common import setup_doc, cover, h, p, code, table

OUT = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '用户使用手册.docx')
OUT = os.path.abspath(OUT)

doc = Document()
setup_doc(doc)
cover(doc, '用户使用手册')

# ============ 1 系统简介 ============
h(doc, '1 系统简介', 1)
h(doc, '1.1 平台定位', 2)
p(doc, '课程智慧教学平台是面向高校课程的智慧教学系统（2026专业实践课程设计成果），'
       '围绕“教、学、练、测、评、析”六个环节，为系统管理员、教师、学生三种角色提供一体化教学支持：'
       '课程与班级组织、题库与作业管理、在线考试与自动判分、AI 助教、知识图谱、在线编程实验评测等。', first_indent=True)
p(doc, '平台内置 AI 助教采用“规则引擎（离线）+ 可选大模型（DeepSeek 等 OpenAI 兼容接口）”双模式；'
       '在线评测在服务端完成 Java 代码的编译、运行与测试用例比对，无需学生安装本地环境。', first_indent=True)

h(doc, '1.2 九大功能概览', 2)
table(doc,
      ['模块', '主要功能', '主要使用者'],
      [['用户管理', '登录/注册、教师账号管理、批量导入学生建号、个人信息与密码', '管理员/教师/学生'],
       ['课程管理', '课程创建/编辑/搜索、富文本介绍、班级关联、开课/结课', '管理员/教师'],
       ['班级和学生管理', '年级分组、班级创建、学生添加/移除/批量导入', '管理员/教师'],
       ['作业管理', '布置/提交/批改，状态自动计算，迟交标记', '教师/学生'],
       ['课程AI助教', '多会话聊天、知识点讲解、题目检索、作业一键AI解析', '学生'],
       ['题型和题库管理', '题型管理、五种题型题目录入、知识点关联、批量操作', '教师'],
       ['考试管理', '组卷、定时开考、倒计时自动交卷、客观题自动判分、主观题批改、成绩分析', '教师/学生'],
       ['课程知识图谱', '章节/知识点维护、力导向图谱、知识点与资源关联', '教师（维护）/学生（浏览）'],
       ['实验和执行评测管理', '实验创建、在线Java编程、编译运行评测、提交记录', '教师/学生']],
      widths=[3.2, 8.6, 4.0], size=9)

h(doc, '1.3 运行环境', 2)
table(doc,
      ['软件/环境', '版本/要求', '说明'],
      [['操作系统', 'Windows 10 / 11（64 位）', '开发与部署环境'],
       ['JDK', '1.8 及以上', '后端运行；评测功能依赖内置 javac 编译器'],
       ['Maven', '3.x', '后端构建，建议配置阿里云镜像'],
       ['MySQL', '5.7', 'utf8mb4 字符集，默认账号 root/12345678'],
       ['Node.js', '16 及以上', '仅前端开发模式需要'],
       ['浏览器', 'Microsoft Edge 或其他现代浏览器', '访问系统']],
      widths=[3.0, 5.4, 7.4])

h(doc, '1.4 角色说明', 2)
table(doc,
      ['角色', '标识', '主要职责'],
      [['系统管理员', 'ADMIN', '账号与用户管理、平台数据看板'],
       ['教师', 'TEACHER', '课程、班级、题库、作业、考试、知识图谱、实验的创建与管理'],
       ['学生', 'STUDENT', '课程学习、作业提交、在线考试、AI 助教、实验练习']],
      widths=[2.8, 2.6, 10.4])

# ============ 2 安装与启动 ============
h(doc, '2 安装与启动', 1)
h(doc, '2.1 环境准备', 2)
p(doc, '1) 安装 JDK 8 并配置 JAVA_HOME。启动脚本默认路径为 C:\\Program Files\\Java\\jdk1.8.0_121，'
       '如实际安装路径不同，请修改 start-backend.bat 中的 JAVA_HOME；', first_indent=True)
p(doc, '2) 安装 Maven 3.x，建议配置阿里云镜像以加速依赖下载；', first_indent=True)
p(doc, '3) 安装并启动 MySQL 5.7 服务，默认账号 root、密码 12345678（修改方法见 6 节 FAQ）；', first_indent=True)
p(doc, '4) 仅前端开发模式需要：安装 Node.js 16 及以上版本；', first_indent=True)
p(doc, '5) 将项目目录（01-源代码、02-数据库、03-文档）放置到本地磁盘并进入项目根目录。', first_indent=True)

h(doc, '2.2 数据库初始化', 2)
p(doc, '（1）自动初始化（推荐）：后端首次启动时自动完成，无需手动建库。具体过程为：', first_indent=True)
p(doc, '1) 通过 JDBC 连接参数 createDatabaseIfNotExist=true 自动创建数据库 teaching_platform；', first_indent=True)
p(doc, '2) 自动执行 classpath 下的 schema.sql，创建 20 张数据表；', first_indent=True)
p(doc, '3) 检测用户表为空时，自动写入演示数据（演示账号、4 个班级、2 门课程、题库、作业、考试、实验等）。', first_indent=True)
p(doc, '（2）导入完整备份（可选）：如需恢复含演示数据的完整环境，在项目根目录执行 MySQL 客户端导入命令：', first_indent=True)
code(doc, 'mysql -uroot -p12345678 teaching_platform < "02-数据库\\teaching_platform完整备份.sql"')
p(doc, '（3）备份命令示例（mysqldump 导出，供日常备份使用）：', first_indent=True)
code(doc, 'mysqldump -uroot -p12345678 --default-character-set=utf8mb4 teaching_platform > teaching_platform完整备份.sql')

h(doc, '2.3 启动步骤', 2)
p(doc, '方式一：开发模式（前后端分离，推荐开发调试使用）', bold=True)
p(doc, '1) 双击 01-源代码\\start-backend.bat，启动后端服务（端口 8080）。首次启动会自动建库建表并写入演示数据，'
       '请确保 MySQL 服务已启动；', first_indent=True)
p(doc, '2) 双击 01-源代码\\start-frontend.bat，启动前端开发服务（端口 5173）；', first_indent=True)
p(doc, '3) 打开浏览器访问 http://localhost:5173 进入登录页。', first_indent=True)
p(doc, '方式二：单端口部署（生产模式，前端产物内置在后端 jar 中）', bold=True, space_before=6)
code(doc, 'cd backend\nmvn package -DskipTests\njava -jar target/teaching-platform-1.0.0.jar')
p(doc, '启动完成后浏览器访问 http://localhost:8080 即可，前端页面与接口同端口。'
       '该方式仅需启动后端，无需 Node.js 环境。', first_indent=True)

h(doc, '2.4 演示账号', 2)
p(doc, '系统初始化后内置以下演示账号（登录页亦有演示账号提示）：', first_indent=True)
table(doc,
      ['角色', '账号', '密码', '说明'],
      [['管理员', 'admin', 'admin123', '系统管理'],
       ['教师', 'teacher1、teacher2', '123456', '授课教师'],
       ['学生', '2024010101～2024010110、2024010201～2024010210、\n2023010101～2023010110、2023010201～2023010210',
        '123456', '共 40 名演示学生，登录名为学号']],
      widths=[2.4, 7.6, 2.2, 3.6], size=9, center_cols=(0, 2))

# ============ 3 管理员操作指南 ============
h(doc, '3 管理员操作指南', 1)
h(doc, '3.1 登录', 2)
p(doc, '1) 打开平台地址（开发模式 http://localhost:5173，单端口部署 http://localhost:8080）；', first_indent=True)
p(doc, '2) 输入管理员账号 admin、密码 admin123；', first_indent=True)
p(doc, '3) 点击“登录”，成功后进入管理员数据看板。', first_indent=True)
h(doc, '3.2 数据看板', 2)
p(doc, '登录后默认进入数据看板，展示平台用户、课程、班级、考试等整体统计数据。'
       '侧边菜单仅显示管理员可用功能（数据看板、用户管理等）。', first_indent=True)
h(doc, '3.3 用户管理', 2)
h(doc, '3.3.1 新增教师', 3)
p(doc, '1) 点击侧边菜单“用户管理”，进入用户列表；', first_indent=True)
p(doc, '2) 点击“新增教师”按钮；', first_indent=True)
p(doc, '3) 填写用户名、初始密码（至少 6 位）、姓名，选填邮箱、电话；', first_indent=True)
p(doc, '4) 点击保存。新增成功后教师可用该账号登录（角色为 TEACHER）。', first_indent=True)
h(doc, '3.3.2 禁用/启用账号', 3)
p(doc, '1) 在用户列表中找到目标账号；', first_indent=True)
p(doc, '2) 点击“禁用”，该账号立即无法登录；点击“启用”恢复正常；', first_indent=True)
p(doc, '3) 说明：管理员账号不可被禁用，系统会拦截该操作。', first_indent=True)
h(doc, '3.3.3 重置密码', 3)
p(doc, '1) 在用户列表中找到目标账号；', first_indent=True)
p(doc, '2) 点击“重置密码”；', first_indent=True)
p(doc, '3) 输入新密码（至少 6 位）并确认保存；', first_indent=True)
p(doc, '4) 保存后该账号旧密码失效，须使用新密码登录。', first_indent=True)

# ============ 4 教师操作指南 ============
h(doc, '4 教师操作指南', 1)
h(doc, '4.1 教学工作台', 2)
p(doc, '教师登录后进入教学工作台，顶部统计卡片展示：我的课程、题目数、作业数、考试数、实验数、学生数、'
       '待批作业、待批试卷等（演示环境：课程 1、题目 15、作业 2、考试 1、实验 2、学生 40、待批作业 3、待批试卷 3），'
       '点击可跳转到对应功能页面。', first_indent=True)
h(doc, '4.2 课程管理', 2)
p(doc, '创建课程：', bold=True)
p(doc, '1) 进入“课程管理”，点击“创建课程”；', first_indent=True)
p(doc, '2) 填写课程名称、课程编号，选择授课教师；', first_indent=True)
p(doc, '3) 在富文本编辑器中编写课程介绍，维护课程大纲；', first_indent=True)
p(doc, '4) 勾选关联班级（可多选）；', first_indent=True)
p(doc, '5) 点击保存。', first_indent=True)
p(doc, '编辑课程：打开课程详情，修改介绍、大纲、关联班级后保存。', first_indent=True)
p(doc, '状态管理：详情页可将课程设为“开课（OPEN）”或“结课（CLOSED）”。', first_indent=True)
p(doc, '删除课程：列表点击删除并确认；列表支持按名称/编号搜索。', first_indent=True)
h(doc, '4.3 班级管理', 2)
p(doc, '创建班级：', bold=True)
p(doc, '1) 进入“班级管理”；', first_indent=True)
p(doc, '2) 点击“创建班级”；', first_indent=True)
p(doc, '3) 填写年级（如 2024级）、专业、班级名称，选择班主任；', first_indent=True)
p(doc, '4) 保存。班级列表按年级分组展示，显示班级名、班主任、学生人数、成立时间。', first_indent=True)
p(doc, '批量导入学生名单：', bold=True)
p(doc, '1) 打开班级详情，进入学生管理，选择“批量导入”；', first_indent=True)
p(doc, '2) 粘贴学生名单，每行一名学生，格式为“学号,姓名”（英文逗号分隔），例如：', first_indent=True)
code(doc, '2024010111,张三\n2024010112,李四')
p(doc, '3) 提交导入。系统为不存在的学号自动创建学生账号（登录名为学号，默认密码 123456），'
       '已存在的学号直接加入班级，并返回创建/加入数量与失败明细。', first_indent=True)
p(doc, '手动添加学生：输入学生学号后点击添加，仅学生账号可加入班级。', first_indent=True)
p(doc, '移除学生：在学生列表点击“移除”并确认，学生移出班级。', first_indent=True)
h(doc, '4.4 题库管理', 2)
p(doc, '题型管理：', bold=True)
p(doc, '1) 进入“题型与题库”，先选择课程；', first_indent=True)
p(doc, '2) 题型列表显示各题型及题目数量，可新增、编辑、删除题型；', first_indent=True)
p(doc, '3) 题型下已有题目时禁止删除，系统会给出提示。', first_indent=True)
p(doc, '添加题目：', bold=True)
p(doc, '1) 选择题型后点击“新增题目”；', first_indent=True)
p(doc, '2) 填写题干、解析、难度，可关联知识点；', first_indent=True)
p(doc, '3) 按题型录入答案：单选填写选项（A～D）并指定正确选项；判断选择“正确/错误”；'
       '填空填写参考答案；简答填写参考答案；编程填写参考答案代码与题意说明；', first_indent=True)
p(doc, '4) 保存。题目列表支持按条件检索与批量删除。', first_indent=True)
h(doc, '4.5 作业管理', 2)
p(doc, '布置作业：', bold=True)
p(doc, '1) 进入“作业管理”，点击“布置作业”；', first_indent=True)
p(doc, '2) 选择课程与班级（可多选）；', first_indent=True)
p(doc, '3) 设置开始时间与截止时间；', first_indent=True)
p(doc, '4) 用富文本编辑作业要求，可关联知识点；', first_indent=True)
p(doc, '5) 发布，发布后学生端可见。', first_indent=True)
p(doc, '查看提交：列表显示已提交/总人数；作业状态（未开始/进行中/已截止）按当前时间自动计算；'
       '迟交的提交带“迟交”标记。', first_indent=True)
p(doc, '批改作业：', bold=True)
p(doc, '1) 打开学生提交；', first_indent=True)
p(doc, '2) 输入分数（0～100）；', first_indent=True)
p(doc, '3) 填写评语；', first_indent=True)
p(doc, '4) 保存，学生端即时可见分数与评语。', first_indent=True)
h(doc, '4.6 考试管理', 2)
p(doc, '创建考试：', bold=True)
p(doc, '1) 进入“考试管理”，点击“创建考试”；', first_indent=True)
p(doc, '2) 填写考试名称、时长（分钟）、开始与结束时间；', first_indent=True)
p(doc, '3) 选择关联课程与班级；', first_indent=True)
p(doc, '4) 保存。列表显示时长、开始时间、关联班级，状态按起止时间自动计算。', first_indent=True)
p(doc, '组卷：进入考试设置，从题库按题型选题并设置每题分值，保存试卷。', first_indent=True)
p(doc, '发布与开考：到达开始时间后，关联班级学生即可在“我的考试”中进入答题；到达结束时间系统自动交卷。', first_indent=True)
p(doc, '考试记录：查看考生列表与状态（未开始/进行中/已交卷），打开答卷查看作答详情。', first_indent=True)
p(doc, '批改主观题：', bold=True)
p(doc, '1) 打开学生答卷；', first_indent=True)
p(doc, '2) 对主观题逐题打分（客观题已自动判分）；', first_indent=True)
p(doc, '3) 保存后系统汇总最终成绩。', first_indent=True)
p(doc, '成绩分析：查看平均分、最高/最低分、分数段分布图、每题正确率（图表由 ECharts 渲染）。', first_indent=True)
h(doc, '4.7 知识图谱', 2)
p(doc, '章节与知识点维护：', bold=True)
p(doc, '1) 进入“知识图谱”；', first_indent=True)
p(doc, '2) 在“章节”标签页对章节进行增删改查与排序；', first_indent=True)
p(doc, '3) 在“知识点”标签页维护知识点（增删改查、搜索）。', first_indent=True)
p(doc, '关联资源：在题目、作业、实验编辑页选择关联知识点，相关页面“查看”时展示所涉及知识点。', first_indent=True)
p(doc, '图谱查看：“图谱”标签页以 ECharts 力导向图展示章节-知识点层级与知识点共现关联；'
       '点击节点可查看其关联的题目、作业、实验。', first_indent=True)
h(doc, '4.8 实验管理', 2)
p(doc, '创建实验：', bold=True)
p(doc, '1) 进入“实验管理”，点击“创建实验”；', first_indent=True)
p(doc, '2) 用富文本填写实验要求；', first_indent=True)
p(doc, '3) 填写模板代码（学生初始代码）；', first_indent=True)
p(doc, '4) 填写测试用例，JSON 数组格式，每项包含输入与期望输出，例如：', first_indent=True)
code(doc, '[{"input":"2 3","expected":"5"}]')
p(doc, '多组用例依次添加，例如：', first_indent=True)
code(doc, '[{"input":"2 3","expected":"5"},{"input":"10 20","expected":"30"}]')
p(doc, '5) 设置评测时限（默认 5 秒），可关联知识点；', first_indent=True)
p(doc, '6) 保存。', first_indent=True)
p(doc, '查看提交：进入实验详情，查看全部学生的提交记录、每组用例的输入/期望/实际/耗时/通过状态、'
       '得分与编译错误信息。', first_indent=True)

# ============ 5 学生操作指南 ============
h(doc, '5 学生操作指南', 1)
h(doc, '5.1 学习看板', 2)
p(doc, '学生登录后进入学习看板，展示我的课程、待办作业、进行中的考试等汇总信息。', first_indent=True)
h(doc, '5.2 我的课程', 2)
p(doc, '查看已加入课程列表与详情，包括课程介绍、大纲、授课教师与所涉及知识点。', first_indent=True)
h(doc, '5.3 作业提交', 2)
p(doc, '1) 进入“我的作业”，列表按课程/状态筛选（未开始/进行中/已截止）；', first_indent=True)
p(doc, '2) 打开进行中的作业，填写作答内容；', first_indent=True)
p(doc, '3) 在截止时间前点击提交；', first_indent=True)
p(doc, '4) 提交后可查看分数与教师评语。', first_indent=True)
p(doc, '注意：截止时间后系统禁止提交，页面会拒绝并提示，请务必在截止前完成。', first_indent=True)
h(doc, '5.4 在线考试', 2)
p(doc, '1) 进入“我的考试”，在考试开始时间后点击“开始考试”进入答题；', first_indent=True)
p(doc, '2) 页面显示倒计时，到达结束时间系统自动交卷；', first_indent=True)
p(doc, '3) 完成客观题与主观题作答后点击“交卷”（也可等待自动交卷）；', first_indent=True)
p(doc, '4) 交卷后客观题自动判分；主观题显示“待批改”，教师批改后可查看最终成绩与答卷详情。', first_indent=True)
h(doc, '5.5 AI助教', 2)
p(doc, '新建会话：进入“AI助教”，点击“新建会话”，输入会话名称。', first_indent=True)
p(doc, '提问：', bold=True)
p(doc, '1) 在会话输入框提问，例如“讲讲基本语法与数据类型”“什么是继承与多态”；', first_indent=True)
p(doc, '2) 系统返回知识点讲解及相关题目。默认使用内置规则引擎（离线可用）；'
       '如已配置大模型，则自动使用大模型回复。', first_indent=True)
p(doc, '作业一键AI解析：', bold=True)
p(doc, '1) 在会话界面打开“作业”菜单；', first_indent=True)
p(doc, '2) 选择一份作业并点击“AI解析”；', first_indent=True)
p(doc, '3) 系统自动生成解析会话，输出解题思路、涉及知识点与相关练习题。', first_indent=True)
p(doc, '会话管理：会话列表支持切换会话、查看历史消息。', first_indent=True)
h(doc, '5.6 知识图谱浏览', 2)
p(doc, '进入“知识图谱”（只读），浏览课程章节-知识点力导向图；点击节点查看关联的题目、作业、实验。', first_indent=True)
h(doc, '5.7 实验练习', 2)
p(doc, '1) 进入“实验练习”，选择实验，查看实验要求与模板代码；', first_indent=True)
p(doc, '2) 在代码编辑器中编写 Java 代码。注意：代码必须包含 public class Main，类名须为 Main，'
       '不要使用 package 语句；', first_indent=True)
p(doc, '3) 点击“编译运行”查看运行结果（也可直接提交评测）；', first_indent=True)
p(doc, '4) 点击“提交评测”，服务端编译代码并逐组运行测试用例；', first_indent=True)
p(doc, '5) 查看评测结果：每组用例的输入/期望输出/实际输出/耗时/通过状态、编译错误信息、总分与状态'
       '（PASS 全部通过 / FAIL 部分通过 / COMPILE_ERROR 编译错误 / 运行超时）；', first_indent=True)
p(doc, '6) 在“我的提交”中查看历史提交记录。', first_indent=True)
h(doc, '5.8 个人中心', 2)
p(doc, '修改个人信息（姓名、邮箱、电话等）；修改密码需输入原密码并校验通过。', first_indent=True)

# ============ 6 常见问题 ============
h(doc, '6 常见问题（FAQ）', 1)
h(doc, 'Q1 后端启动失败或提示端口被占用怎么办？', 2)
p(doc, '默认端口为 8080（前端开发模式 5173）。可先执行 netstat -ano | findstr 8080 查看占用进程并结束它；'
       '或修改 backend\\src\\main\\resources\\application.yml 中的 server.port，前端端口在 frontend 的 Vite 配置中修改。', first_indent=True)
h(doc, 'Q2 提示数据库连接失败（Access denied / Communications link failure）？', 2)
p(doc, '确认 MySQL 服务已启动；确认 application.yml 中的用户名与密码正确（默认 root/12345678），'
       '连接地址为 localhost:3306。数据库 teaching_platform 无需手动创建，启动时自动建立。', first_indent=True)
h(doc, 'Q3 如何修改 MySQL 连接配置（密码等）？', 2)
p(doc, '编辑 backend\\src\\main\\resources\\application.yml 中 spring.datasource 节点'
       '（url / username / password），修改后重启后端生效。', first_indent=True)
h(doc, 'Q4 如何接入 AI 大模型？', 2)
p(doc, '编辑 application.yml 中 tpt.ai 节点：enabled: true；base-url 填写大模型地址（如 https://api.deepseek.com）；'
       'api-key 填写密钥；model 填写模型名（如 deepseek-chat）。配置示例如下：', first_indent=True)
code(doc, 'tpt:\n  ai:\n    enabled: true\n    base-url: https://api.deepseek.com\n    api-key: "sk-你的密钥"\n    model: deepseek-chat')
p(doc, 'api-key 留空时系统自动使用内置规则引擎（离线可用，无需联网与密钥）。', first_indent=True)
h(doc, 'Q5 学生忘记密码怎么办？', 2)
p(doc, '由管理员在“用户管理”中对该账号执行“重置密码”（新密码至少 6 位），'
       '学生使用新密码登录后可在个人中心自行修改。', first_indent=True)
h(doc, 'Q6 实验评测一直编译错误怎么办？', 2)
p(doc, '确认代码包含 public class Main 且类名为 Main；不要使用 package 语句；'
       '查看评测结果页中的编译错误信息逐条修改。评测默认时限 5 秒，超时会判定失败。', first_indent=True)
h(doc, 'Q7 截止时间过了还能提交作业吗？', 2)
p(doc, '不能。作业截止后系统拒绝提交，请留意作业截止时间，务必在截止前完成。', first_indent=True)
h(doc, 'Q8 如何备份数据库？', 2)
p(doc, '使用 mysqldump 导出（项目 02-数据库 目录中已提供一份完整备份）：', first_indent=True)
code(doc, 'mysqldump -uroot -p12345678 --default-character-set=utf8mb4 teaching_platform > teaching_platform完整备份.sql')
p(doc, '恢复时使用 mysql 命令导入。', first_indent=True)
h(doc, 'Q9 页面能打开但接口报 401 怎么办？', 2)
p(doc, '登录状态已过期。请重新登录以获取新的 token；若仍未解决，请确认后端服务正常启动。', first_indent=True)

doc.save(OUT)
print('saved:', OUT)
print('size:', os.path.getsize(OUT))
