package com.tpt.config;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.tpt.entity.AiMessage;
import com.tpt.entity.AiSession;
import com.tpt.entity.Clazz;
import com.tpt.entity.ClassStudent;
import com.tpt.entity.Course;
import com.tpt.entity.CourseClass;
import com.tpt.entity.Exam;
import com.tpt.entity.ExamClass;
import com.tpt.entity.ExamQuestion;
import com.tpt.entity.ExamRecord;
import com.tpt.entity.Experiment;
import com.tpt.entity.ExperimentSubmission;
import com.tpt.entity.Homework;
import com.tpt.entity.HomeworkSubmission;
import com.tpt.entity.KnowledgeChapter;
import com.tpt.entity.KnowledgePoint;
import com.tpt.entity.PointLink;
import com.tpt.entity.Question;
import com.tpt.entity.QuestionType;
import com.tpt.entity.User;
import com.tpt.mapper.AiMessageMapper;
import com.tpt.mapper.AiSessionMapper;
import com.tpt.mapper.ClazzMapper;
import com.tpt.mapper.ClassStudentMapper;
import com.tpt.mapper.CourseClassMapper;
import com.tpt.mapper.CourseMapper;
import com.tpt.mapper.ExamClassMapper;
import com.tpt.mapper.ExamMapper;
import com.tpt.mapper.ExamQuestionMapper;
import com.tpt.mapper.ExamRecordMapper;
import com.tpt.mapper.ExperimentMapper;
import com.tpt.mapper.ExperimentSubmissionMapper;
import com.tpt.mapper.HomeworkMapper;
import com.tpt.mapper.HomeworkSubmissionMapper;
import com.tpt.mapper.KnowledgeChapterMapper;
import com.tpt.mapper.KnowledgePointMapper;
import com.tpt.mapper.PointLinkMapper;
import com.tpt.mapper.QuestionMapper;
import com.tpt.mapper.QuestionTypeMapper;
import com.tpt.mapper.UserMapper;
import com.tpt.service.AuthService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 初始化演示数据(仅当用户表为空时执行)
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    private final UserMapper userMapper;
    private final ClazzMapper clazzMapper;
    private final ClassStudentMapper classStudentMapper;
    private final CourseMapper courseMapper;
    private final CourseClassMapper courseClassMapper;
    private final QuestionTypeMapper questionTypeMapper;
    private final QuestionMapper questionMapper;
    private final HomeworkMapper homeworkMapper;
    private final HomeworkSubmissionMapper homeworkSubmissionMapper;
    private final ExamMapper examMapper;
    private final ExamClassMapper examClassMapper;
    private final ExamQuestionMapper examQuestionMapper;
    private final ExamRecordMapper examRecordMapper;
    private final KnowledgeChapterMapper chapterMapper;
    private final KnowledgePointMapper pointMapper;
    private final PointLinkMapper pointLinkMapper;
    private final ExperimentMapper experimentMapper;
    private final ExperimentSubmissionMapper experimentSubmissionMapper;
    private final AiSessionMapper aiSessionMapper;
    private final AiMessageMapper aiMessageMapper;
    private final AuthService authService;

    @Override
    @Transactional
    public void run(String... args) {
        if (userMapper.selectCount(null) > 0) {
            return;
        }
        log.info("开始初始化演示数据...");
        LocalDateTime now = LocalDateTime.now();

        // ===== 用户 =====
        User admin = user("admin", "admin123", "系统管理员", "ADMIN", null);
        User t1 = user("teacher1", "123456", "王老师", "TEACHER", null);
        User t2 = user("teacher2", "123456", "李老师", "TEACHER", null);

        // ===== 班级 =====
        Clazz c1 = clazz("计算机科学与技术1班", "2024级", "计算机科学与技术", t1.getId());
        Clazz c2 = clazz("计算机科学与技术2班", "2024级", "计算机科学与技术", t1.getId());
        Clazz c3 = clazz("软件工程1班", "2023级", "软件工程", t2.getId());
        Clazz c4 = clazz("软件工程2班", "2023级", "软件工程", t2.getId());

        // ===== 学生 =====
        List<User> stu1 = students("20240101", c1, new String[]{
                "张伟", "李娜", "王芳", "刘洋", "陈静", "杨帆", "赵磊", "孙丽", "周强", "吴敏"});
        List<User> stu2 = students("20240102", c2, new String[]{
                "陈子涵", "林思远", "黄雨桐", "徐嘉豪", "朱雨菲", "胡浩然", "郭思彤", "何俊杰", "高梦洁", "罗文博"});
        List<User> stu3 = students("20230101", c3, new String[]{
                "孙昊然", "李诗涵", "周子轩", "王梓萱", "吴俊熙", "刘欣怡", "陈志远", "赵语嫣", "黄嘉懿", "周博涛"});
        List<User> stu4 = students("20230102", c4, new String[]{
                "刘思琪", "王宇轩", "李佳宁", "张浩宇", "陈思雨", "杨子浩", "赵梦琪", "黄文轩", "徐婉清", "何宇航"});

        // ===== 课程 =====
        Course javaCourse = course("Java程序设计", "CS101", t1.getId(),
                "<h3>课程介绍</h3><p>本课程系统讲授Java语言基础、面向对象编程思想、集合框架与IO、异常处理等内容，"
                        + "通过大量编程实践培养学生的程序设计能力。</p>",
                "<ol><li>Java语言基础</li><li>面向对象编程</li><li>集合框架与IO</li><li>异常处理与多线程</li></ol>");
        Course dbCourse = course("数据库原理", "CS203", t2.getId(),
                "<h3>课程介绍</h3><p>本课程讲授关系数据库基础理论、SQL语言、数据库设计与事务管理等核心知识，"
                        + "结合MySQL进行实践训练。</p>",
                "<ol><li>关系数据库基础</li><li>SQL语言</li><li>数据库设计</li><li>事务管理</li></ol>");
        linkCourseClass(javaCourse.getId(), c1.getId());
        linkCourseClass(javaCourse.getId(), c2.getId());
        linkCourseClass(dbCourse.getId(), c3.getId());
        linkCourseClass(dbCourse.getId(), c4.getId());

        // ===== 题型 =====
        QuestionType jt1 = qtype(javaCourse.getId(), "单选题", "四选一");
        QuestionType jt2 = qtype(javaCourse.getId(), "判断题", "判断对错");
        QuestionType jt3 = qtype(javaCourse.getId(), "填空题", "填写空白");
        QuestionType jt4 = qtype(javaCourse.getId(), "简答题", "文字作答");
        QuestionType jt5 = qtype(javaCourse.getId(), "编程题", "编写代码");
        QuestionType dt1 = qtype(dbCourse.getId(), "单选题", "四选一");
        QuestionType dt2 = qtype(dbCourse.getId(), "判断题", "判断对错");
        QuestionType dt3 = qtype(dbCourse.getId(), "简答题", "文字作答");
        QuestionType dt4 = qtype(dbCourse.getId(), "填空题", "补全SQL关键字、函数或子句");
        QuestionType dt5 = qtype(dbCourse.getId(), "编程题", "编写SQL查询语句");

        // ===== 知识图谱 =====
        KnowledgeChapter jc1 = chapter(javaCourse.getId(), "第1章 Java语言基础", "Java语法、数据类型、运算符与流程控制", 1);
        KnowledgeChapter jc2 = chapter(javaCourse.getId(), "第2章 面向对象编程", "类与对象、继承、多态、接口", 2);
        KnowledgeChapter jc3 = chapter(javaCourse.getId(), "第3章 集合框架与IO", "常用集合类与IO流", 3);
        KnowledgePoint jp1 = point(javaCourse.getId(), jc1.getId(), "基本语法与数据类型", "关键字、标识符、8种基本数据类型与引用类型", 1);
        KnowledgePoint jp2 = point(javaCourse.getId(), jc1.getId(), "运算符与流程控制", "算术/关系/逻辑运算符，if/switch/循环语句", 2);
        KnowledgePoint jp3 = point(javaCourse.getId(), jc2.getId(), "类与对象", "类的定义、对象创建、构造方法、封装", 1);
        KnowledgePoint jp4 = point(javaCourse.getId(), jc2.getId(), "继承与多态", "继承、方法重写、多态、Object类", 2);
        KnowledgePoint jp5 = point(javaCourse.getId(), jc2.getId(), "接口与抽象类", "接口定义与实现、抽象类、二者区别", 3);
        KnowledgePoint jp6 = point(javaCourse.getId(), jc3.getId(), "集合框架", "List/Set/Map接口及常用实现类", 1);
        KnowledgePoint jp7 = point(javaCourse.getId(), jc3.getId(), "文件与IO流", "File类、字节流与字符流", 2);

        KnowledgeChapter dc1 = chapter(dbCourse.getId(), "第1章 关系数据库基础", "关系模型与数据库设计", 1);
        KnowledgeChapter dc2 = chapter(dbCourse.getId(), "第2章 SQL语言", "数据查询与更新", 2);
        KnowledgePoint dp1 = point(dbCourse.getId(), dc1.getId(), "关系模型", "关系、元组、属性、主键与外键", 1);
        KnowledgePoint dp2 = point(dbCourse.getId(), dc1.getId(), "数据库设计范式", "第一/二/三范式的定义与应用", 2);
        KnowledgePoint dp3 = point(dbCourse.getId(), dc2.getId(), "数据查询", "SELECT语句、连接查询、分组与聚合", 1);
        KnowledgePoint dp4 = point(dbCourse.getId(), dc2.getId(), "数据更新与事务", "INSERT/UPDATE/DELETE、事务ACID", 2);

        // ===== 题目(Java) =====
        Question jq1 = question(javaCourse.getId(), jt1.getId(), "Java中用于定义常量的关键字是？",
                opts("A. final", "B. static", "C. const", "D. abstract"), "A",
                "final修饰的变量为常量，一旦赋值不可修改。", 1);
        Question jq2 = question(javaCourse.getId(), jt1.getId(), "下列哪个不是Java的基本数据类型？",
                opts("A. int", "B. boolean", "C. String", "D. double"), "C",
                "String是引用类型，位于java.lang包；int/boolean/double都是基本类型。", 1);
        Question jq3 = question(javaCourse.getId(), jt1.getId(), "面向对象三大特性不包括下列哪一项？",
                opts("A. 封装", "B. 继承", "C. 多态", "D. 反射"), "D",
                "封装、继承、多态是面向对象三大特性，反射是语言机制。", 1);
        Question jq4 = question(javaCourse.getId(), jt1.getId(), "Object类的equals方法默认比较的是？",
                opts("A. 对象的值", "B. 引用地址", "C. 哈希码", "D. 类型"), "B",
                "Object的equals默认使用==比较引用地址，需要按值比较时应重写。", 2);
        Question jq5 = question(javaCourse.getId(), jt1.getId(), "下列集合类中线程安全的是？",
                opts("A. ArrayList", "B. HashMap", "C. Vector", "D. HashSet"), "C",
                "Vector的方法使用synchronized修饰，是线程安全的。", 2);
        Question jq6 = question(javaCourse.getId(), jt2.getId(), "Java是纯面向对象的编程语言，不支持面向过程编程。",
                null, "错误", "Java支持在静态方法中编写面向过程风格的代码。", 1);
        Question jq7 = question(javaCourse.getId(), jt2.getId(), "接口中的方法默认是public abstract的。",
                null, "正确", "Java 8之前接口方法默认public abstract；Java 8后新增default/static方法。", 1);
        Question jq8 = question(javaCourse.getId(), jt2.getId(), "Java中一个类可以同时继承多个父类。",
                null, "错误", "Java是单继承，一个类只能有一个直接父类，但可以实现多个接口。", 1);
        Question jq9 = question(javaCourse.getId(), jt3.getId(), "Java中用于定义类的关键字是____。",
                null, "class", "class关键字用于声明类。", 1);
        Question jq10 = question(javaCourse.getId(), jt3.getId(), "Java中用于定义接口的关键字是____。",
                null, "interface", "interface关键字用于声明接口。", 1);
        Question jq11 = question(javaCourse.getId(), jt3.getId(), "Java源文件编译后生成的字节码文件扩展名是____。",
                null, ".class", "javac编译.java源文件生成.class字节码文件。", 1);
        Question jq12 = question(javaCourse.getId(), jt4.getId(), "简述方法重载(Overload)和方法重写(Override)的区别。",
                null, "重载：同一类中方法名相同、参数列表不同，与返回值无关，编译期多态；"
                        + "重写：子类重新定义父类方法，方法签名相同，运行期多态，配合继承使用。",
                "从定义位置、方法签名、多态类型三方面作答。", 2);
        Question jq13 = question(javaCourse.getId(), jt4.getId(), "简述Java中\"==\"与equals方法的区别。",
                null, "==比较基本类型时比较值，比较引用类型时比较地址；equals默认与==相同，"
                        + "String等类重写后按内容比较。",
                "区分基本类型与引用类型两种情况说明。", 2);
        Question jq14 = question(javaCourse.getId(), jt5.getId(), "从键盘输入两个整数，输出它们的和。",
                null, "import java.util.Scanner;\npublic class Main {\n  public static void main(String[] args) {\n"
                        + "    Scanner sc = new Scanner(System.in);\n    int a = sc.nextInt();\n"
                        + "    int b = sc.nextInt();\n    System.out.println(a + b);\n  }\n}",
                "使用Scanner读取两个整数相加输出。", 1);
        Question jq15 = question(javaCourse.getId(), jt5.getId(), "输出1到100之间所有能被3整除的数，每行一个。",
                null, "public class Main {\n  public static void main(String[] args) {\n"
                        + "    for (int i = 1; i <= 100; i++) {\n      if (i % 3 == 0) System.out.println(i);\n    }\n  }\n}",
                "for循环遍历并用%判断整除。", 1);
        Question jq16 = question(javaCourse.getId(), jt1.getId(),
                "在Java中，下列哪种方式可以正确创建一个长度为5的int数组？",
                opts("A. int[] arr = new int[5];", "B. int arr[5];",
                        "C. int[] arr = new int(5);", "D. int arr = new int[5];"),
                "A", "Java创建数组使用 new 类型[长度] 的语法，int arr[5]; 和 new int(5) 都不是合法写法。", 2);
        Question jq17 = question(javaCourse.getId(), jt1.getId(),
                "下列关于String和StringBuilder的说法，正确的是？",
                opts("A. String对象不可变，StringBuilder对象可变", "B. String和StringBuilder都是线程安全的",
                        "C. StringBuilder只能存储基本类型", "D. String不能进行字符串拼接"),
                "A", "String创建后内容不可变；StringBuilder表示可变字符序列，本身不是线程安全的。", 2);
        Question jq18 = question(javaCourse.getId(), jt1.getId(),
                "子类构造方法中，用于调用父类带参构造方法的语句是？",
                opts("A. this(...)", "B. super(...)", "C. parent(...)", "D. extends(...)"),
                "B", "super(...) 用于调用父类构造方法，this(...) 用于调用本类其他构造方法。", 2);
        Question jq19 = question(javaCourse.getId(), jt2.getId(),
                "在try-catch-finally结构中，无论是否发生异常，finally块中的代码通常都会执行。",
                null, "正确", "finally块用于释放资源，除System.exit等特殊情况外都会执行。", 1);
        Question jq20 = question(javaCourse.getId(), jt2.getId(),
                "对String变量使用“+”拼接后，该变量原来指向的字符串对象内容会被修改。",
                null, "错误", "String对象不可变，拼接后会生成新的字符串对象。", 2);
        Question jq21 = question(javaCourse.getId(), jt3.getId(),
                "Java中用于捕获异常的关键字是____。",
                null, "catch", "try块中抛出的异常可以由catch块捕获处理。", 1);
        Question jq22 = question(javaCourse.getId(), jt3.getId(),
                "Java集合框架中，List接口最常用的两个实现类是ArrayList和____。",
                null, "LinkedList", "ArrayList基于动态数组，LinkedList基于双向链表。", 2);
        Question jq23 = question(javaCourse.getId(), jt4.getId(),
                "简述Java中final关键字修饰类、方法和变量时的不同作用。",
                null, "final修饰类表示该类不能被继承；修饰方法表示该方法不能被子类重写；"
                        + "修饰变量表示该变量为常量，只能赋值一次，引用类型变量不能重新指向其他对象。",
                "分别从类、方法、变量三种修饰位置作答。", 2);
        Question jq24 = question(javaCourse.getId(), jt4.getId(),
                "简述ArrayList和LinkedList的主要区别及适用场景。",
                null, "ArrayList底层是动态数组，按下标访问快，中间插入和删除需要移动元素；"
                        + "LinkedList底层是双向链表，插入删除节点快，按下标访问需要遍历。"
                        + "频繁随机访问用ArrayList，频繁在头部或中间增删可用LinkedList。",
                "从底层结构、访问效率、增删效率和使用场景说明。", 2);
        Question jq25 = question(javaCourse.getId(), jt5.getId(),
                "从键盘输入一个整数n，输出1到n的累加和。",
                null, "import java.util.Scanner;\npublic class Main {\n  public static void main(String[] args) {\n"
                        + "    Scanner sc = new Scanner(System.in);\n    int n = sc.nextInt();\n    long sum = 0;\n"
                        + "    for (int i = 1; i <= n; i++) {\n      sum += i;\n    }\n    System.out.println(sum);\n  }\n}",
                "使用循环从1累加到n，用long保存结果避免溢出。", 1);
        Question jq26 = question(javaCourse.getId(), jt5.getId(),
                "从键盘输入一个字符串，判断它是否为回文串（正读和反读相同），是输出YES，否则输出NO。",
                null, "import java.util.Scanner;\npublic class Main {\n  public static void main(String[] args) {\n"
                        + "    Scanner sc = new Scanner(System.in);\n    String s = sc.nextLine();\n"
                        + "    String r = new StringBuilder(s).reverse().toString();\n"
                        + "    System.out.println(s.equals(r) ? \"YES\" : \"NO\");\n  }\n}",
                "使用StringBuilder.reverse()得到反转字符串，再用equals比较内容。", 2);

        // ===== 题目(数据库) =====
        Question dq1 = question(dbCourse.getId(), dt1.getId(), "SQL中用于查询数据的关键字是？",
                opts("A. SELECT", "B. UPDATE", "C. DELETE", "D. INSERT"), "A",
                "SELECT用于数据查询，其余为增删改关键字。", 1);
        Question dq2 = question(dbCourse.getId(), dt1.getId(), "用于消除查询结果中重复行的关键字是？",
                opts("A. DISTINCT", "B. UNIQUE", "C. GROUP BY", "D. ORDER BY"), "A",
                "SELECT DISTINCT可去除重复行。", 1);
        Question dq3 = question(dbCourse.getId(), dt1.getId(), "能避免脏读、但可能出现不可重复读的隔离级别是？",
                opts("A. 读未提交", "B. 读已提交", "C. 可重复读", "D. 串行化"), "B",
                "读已提交(READ COMMITTED)避免脏读，仍可能出现不可重复读与幻读。", 2);
        Question dq4 = question(dbCourse.getId(), dt1.getId(), "关系数据库中主键的主要作用是？",
                opts("A. 唯一标识一行记录", "B. 加快排序", "C. 减少存储空间", "D. 以上都不是"), "A",
                "主键唯一且非空，用于唯一标识表中的每一行。", 1);
        Question dq5 = question(dbCourse.getId(), dt1.getId(), "下列哪个不是MySQL的存储引擎？",
                opts("A. InnoDB", "B. MyISAM", "C. Memory", "D. Oracle"), "D",
                "Oracle是数据库产品而非MySQL存储引擎。", 1);
        Question dq6 = question(dbCourse.getId(), dt2.getId(), "第一范式(1NF)要求表中每个字段不可再分。",
                null, "正确", "1NF要求属性的原子性，字段不可再分。", 1);
        Question dq7 = question(dbCourse.getId(), dt2.getId(), "GROUP BY子句必须与聚合函数一起使用。",
                null, "错误", "GROUP BY可单独使用进行分组去重，不强制搭配聚合函数。", 2);
        Question dq8 = question(dbCourse.getId(), dt3.getId(), "简述内连接(INNER JOIN)和外连接(OUTER JOIN)的区别。",
                null, "内连接只返回两表均满足连接条件的行；左外连接保留左表全部行、右表无匹配时补NULL，"
                        + "右外连接相反，全外连接保留两表全部行。",
                "从返回结果集范围说明。", 2);
        Question dq9 = question(dbCourse.getId(), dt3.getId(), "简述数据库事务的ACID特性。",
                null, "A原子性：事务操作要么全部成功要么全部回滚；C一致性：事务前后数据满足约束；"
                        + "I隔离性：并发事务互不干扰；D持久性：提交后修改永久保存。",
                "四个特性各写一句解释。", 2);
        Question dq10 = question(dbCourse.getId(), dt3.getId(), "简述索引的作用及优缺点。",
                null, "作用：加快数据查询速度。优点：提升检索效率；缺点：占用额外存储空间，"
                        + "插入/更新/删除数据时需要维护索引，降低写性能。",
                "从查询与写入两个角度说明。", 2);
        Question dq11 = question(dbCourse.getId(), dt1.getId(),
                "在SQL查询中，用于对GROUP BY分组后的结果再次筛选的子句是？",
                opts("A. WHERE", "B. HAVING", "C. ORDER BY", "D. LIMIT"), "B",
                "WHERE用于分组前过滤行，HAVING用于分组后过滤组。", 2);
        Question dq12 = question(dbCourse.getId(), dt1.getId(),
                "MySQL中，用于限制SELECT查询返回行数的关键字是？",
                opts("A. LIMIT", "B. WHERE", "C. ORDER BY", "D. DISTINCT"), "A",
                "LIMIT可以指定返回记录的最大数量，常用于分页查询。", 1);
        Question dq13 = question(dbCourse.getId(), dt1.getId(),
                "在SQL中，用于统计查询结果行数的聚合函数是？",
                opts("A. COUNT(*)", "B. SUM", "C. AVG", "D. MAX"), "A",
                "COUNT(*)统计结果集中的行数，SUM/AVG/MAX用于数值计算或求最大值。", 1);
        Question dq14 = question(dbCourse.getId(), dt2.getId(),
                "在SQL中，WHERE子句可以直接对GROUP BY分组后的结果进行筛选。",
                null, "错误", "WHERE在分组前过滤行；分组后的筛选应使用HAVING。", 2);
        Question dq15 = question(dbCourse.getId(), dt2.getId(),
                "InnoDB存储引擎支持事务，可以使用ROLLBACK撤销未提交的事务。",
                null, "正确", "InnoDB支持ACID事务和回滚；MyISAM不支持事务。", 2);
        Question dq16 = question(dbCourse.getId(), dt4.getId(),
                "SQL中用于对查询结果排序的子句是____。",
                null, "ORDER BY", "ORDER BY用于按一个或多个列排序，可配合ASC/DESC。", 1);
        Question dq17 = question(dbCourse.getId(), dt4.getId(),
                "SQL中用于计算某列平均值的聚合函数是____。",
                null, "AVG", "AVG(列名)计算非空值的平均数。", 1);
        Question dq18 = question(dbCourse.getId(), dt4.getId(),
                "SQL中用于合并多个SELECT查询结果（自动去重）的关键字是____。",
                null, "UNION", "UNION合并结果并去重；UNION ALL保留重复行。", 2);
        Question dq19 = question(dbCourse.getId(), dt4.getId(),
                "SQL中判断某个字段值为空时，应使用 IS ____。",
                null, "NULL", "判断空值不能使用= NULL，要使用IS NULL或IS NOT NULL。", 1);
        Question dq20 = question(dbCourse.getId(), dt3.getId(),
                "简述视图（View）是什么，以及使用视图的两个优点。",
                null, "视图是基于SQL查询结果创建的虚拟表，本身不存储数据。"
                        + "优点：简化复杂查询；隐藏底层表结构或敏感字段，提高数据安全性；"
                        + "提供逻辑数据独立性。",
                "答出虚拟表、不存储数据，并说明简化查询或安全控制等优点。", 2);
        Question dq21 = question(dbCourse.getId(), dt3.getId(),
                "简述第三范式（3NF）的含义及其与第二范式（2NF）的关系。",
                null, "在满足2NF的基础上，非主属性不能传递依赖于主键，"
                        + "即非主属性之间不能存在依赖关系。3NF用于减少数据冗余和更新异常。",
                "说明3NF是在2NF基础上消除非主属性对主键的传递依赖。", 2);
        Question dq22 = question(dbCourse.getId(), dt5.getId(),
                "已知成绩表 score(student_id, course, score)，写一条SQL查询每门课程的平均分，并按平均分从高到低排序。",
                null, "SELECT course, AVG(score) AS avg_score FROM score GROUP BY course ORDER BY avg_score DESC;",
                "按course分组，使用AVG(score)计算平均分，再用ORDER BY DESC排序。", 2);
        Question dq23 = question(dbCourse.getId(), dt5.getId(),
                "已知学生表 student(id, student_no, name) 和成绩表 score(student_id, course, score)，"
                        + "查询选修了“数据库原理”课程的学生学号和姓名。",
                null, "SELECT s.student_no, s.name FROM student s JOIN score sc ON sc.student_id = s.id "
                        + "WHERE sc.course = '数据库原理';",
                "通过student_id关联两张表，再用WHERE筛选课程名称。", 2);

        // ===== 题目-知识点关联 =====
        link(javaCourse.getId(), jp1.getId(), "question", jq1.getId());
        link(javaCourse.getId(), jp1.getId(), "question", jq2.getId());
        link(javaCourse.getId(), jp1.getId(), "question", jq9.getId());
        link(javaCourse.getId(), jp1.getId(), "question", jq10.getId());
        link(javaCourse.getId(), jp1.getId(), "question", jq11.getId());
        link(javaCourse.getId(), jp1.getId(), "question", jq14.getId());
        link(javaCourse.getId(), jp3.getId(), "question", jq3.getId());
        link(javaCourse.getId(), jp4.getId(), "question", jq4.getId());
        link(javaCourse.getId(), jp4.getId(), "question", jq12.getId());
        link(javaCourse.getId(), jp4.getId(), "question", jq13.getId());
        link(javaCourse.getId(), jp5.getId(), "question", jq7.getId());
        link(javaCourse.getId(), jp5.getId(), "question", jq8.getId());
        link(javaCourse.getId(), jp6.getId(), "question", jq5.getId());
        link(javaCourse.getId(), jp2.getId(), "question", jq15.getId());
        link(dbCourse.getId(), dp1.getId(), "question", dq4.getId());
        link(dbCourse.getId(), dp1.getId(), "question", dq6.getId());
        link(dbCourse.getId(), dp1.getId(), "question", dq7.getId());
        link(dbCourse.getId(), dp2.getId(), "question", dq6.getId());
        link(dbCourse.getId(), dp3.getId(), "question", dq1.getId());
        link(dbCourse.getId(), dp3.getId(), "question", dq2.getId());
        link(dbCourse.getId(), dp3.getId(), "question", dq8.getId());
        link(dbCourse.getId(), dp4.getId(), "question", dq3.getId());
        link(dbCourse.getId(), dp4.getId(), "question", dq9.getId());
        link(dbCourse.getId(), dp4.getId(), "question", dq10.getId());
        // 新增题目的知识点关联（Java）
        link(javaCourse.getId(), jp1.getId(), "question", jq16.getId());
        link(javaCourse.getId(), jp1.getId(), "question", jq17.getId());
        link(javaCourse.getId(), jp4.getId(), "question", jq18.getId());
        link(javaCourse.getId(), jp1.getId(), "question", jq19.getId());
        link(javaCourse.getId(), jp3.getId(), "question", jq20.getId());
        link(javaCourse.getId(), jp1.getId(), "question", jq21.getId());
        link(javaCourse.getId(), jp6.getId(), "question", jq22.getId());
        link(javaCourse.getId(), jp4.getId(), "question", jq23.getId());
        link(javaCourse.getId(), jp6.getId(), "question", jq24.getId());
        link(javaCourse.getId(), jp2.getId(), "question", jq25.getId());
        link(javaCourse.getId(), jp6.getId(), "question", jq26.getId());
        // 新增题目的知识点关联（数据库）
        link(dbCourse.getId(), dp3.getId(), "question", dq11.getId());
        link(dbCourse.getId(), dp3.getId(), "question", dq12.getId());
        link(dbCourse.getId(), dp3.getId(), "question", dq13.getId());
        link(dbCourse.getId(), dp3.getId(), "question", dq14.getId());
        link(dbCourse.getId(), dp4.getId(), "question", dq15.getId());
        link(dbCourse.getId(), dp3.getId(), "question", dq16.getId());
        link(dbCourse.getId(), dp3.getId(), "question", dq17.getId());
        link(dbCourse.getId(), dp3.getId(), "question", dq18.getId());
        link(dbCourse.getId(), dp3.getId(), "question", dq19.getId());
        link(dbCourse.getId(), dp3.getId(), "question", dq20.getId());
        link(dbCourse.getId(), dp2.getId(), "question", dq21.getId());
        link(dbCourse.getId(), dp3.getId(), "question", dq22.getId());
        link(dbCourse.getId(), dp3.getId(), "question", dq23.getId());

        // ===== 作业 =====
        Homework hw1 = homework(javaCourse.getId(), c1.getId(), "作业一：Java基础编程练习",
                "<h3>作业要求</h3><p>1. 完成教材第一章课后习题第1-5题；</p>"
                        + "<p>2. 编写程序：从键盘输入两个整数，输出它们的和（在实验模块提交验证）；</p>"
                        + "<p>3. 编写程序：输出1~100之间所有能被3整除的数。</p>"
                        + "<p><b>提交说明</b>：将代码与运行结果截图整理后提交。</p>",
                now.minusDays(2), now.plusDays(5), t1.getId());
        link(javaCourse.getId(), jp1.getId(), "homework", hw1.getId());
        link(javaCourse.getId(), jp2.getId(), "homework", hw1.getId());

        Homework hw2 = homework(javaCourse.getId(), c1.getId(), "作业二：面向对象设计",
                "<h3>作业要求</h3><p>设计一个学生类Student，包含姓名、学号、成绩属性，"
                        + "实现成绩统计方法，并编写测试类验证。</p>"
                        + "<p>要求体现封装、继承与多态的应用。</p>",
                now.minusDays(10), now.minusDays(2), t1.getId());
        link(javaCourse.getId(), jp3.getId(), "homework", hw2.getId());
        link(javaCourse.getId(), jp4.getId(), "homework", hw2.getId());

        Homework hw3 = homework(dbCourse.getId(), c3.getId(), "SQL查询练习",
                "<h3>作业要求</h3><p>基于学生选课数据库完成以下查询：</p>"
                        + "<p>1. 查询所有学生的姓名与年龄；</p><p>2. 查询选修了\"数据库原理\"课程的学生名单；</p>"
                        + "<p>3. 统计每门课程的选课人数并按人数降序排列。</p>",
                now.minusDays(1), now.plusDays(3), t2.getId());
        link(dbCourse.getId(), dp3.getId(), "homework", hw3.getId());

        // ===== 作业提交 =====
        hwSubmit(hw1.getId(), stu1.get(0).getId(), "已完成1-5题，代码见附件，运行结果正确。", "90.0",
                "完成质量高，注意代码注释规范。", now.minusDays(1));
        hwSubmit(hw1.getId(), stu1.get(1).getId(), "完成了全部题目，编程题使用Scanner实现。", "85.0",
                "思路正确，变量命名可再规范。", now.minusDays(1));
        hwSubmit(hw1.getId(), stu1.get(2).getId(), "已完成基础题，编程题第二题未完成。", "70.0",
                "第2题未完成，请补充。", now.minusHours(20));
        hwSubmit(hw1.getId(), stu1.get(3).getId(), "全部完成，两题程序均通过自测。", null, null, now.minusHours(10));
        hwSubmit(hw1.getId(), stu1.get(4).getId(), "已完成，代码有详细注释。", null, null, now.minusHours(5));

        hwSubmit(hw2.getId(), stu1.get(0).getId(), "实现了Student类及子类，含成绩统计方法。", "92.0",
                "设计合理，继承与多态运用得当。", now.minusDays(4));
        hwSubmit(hw2.getId(), stu1.get(1).getId(), "完成Student类设计，测试通过。", "88.0", "整体不错。", now.minusDays(4));
        hwSubmit(hw2.getId(), stu1.get(2).getId(), "实现了基本封装，多态部分欠缺。", "75.0", "多态体现不足。", now.minusDays(3));
        hwSubmit(hw2.getId(), stu1.get(3).getId(), "完成全部要求，附测试截图。", "95.0", "优秀。", now.minusDays(3));
        hwSubmit(hw2.getId(), stu1.get(4).getId(), "基本完成。", "80.0", "可进一步优化设计。", now.minusDays(3));
        hwSubmit(hw2.getId(), stu1.get(5).getId(), "已完成设计，请批改。", null, null, now.minusDays(3));

        hwSubmit(hw3.getId(), stu3.get(0).getId(), "已完成三条SQL查询，结果正确。", null, null, now.minusHours(6));
        hwSubmit(hw3.getId(), stu3.get(1).getId(), "第3题分组统计使用了HAVING。", "88.0", "SQL书写规范。", now.minusHours(6));
        hwSubmit(hw3.getId(), stu3.get(2).getId(), "已完成。", null, null, now.minusHours(2));

        // ===== 考试 =====
        Exam exam1 = exam(javaCourse.getId(), "Java程序设计期中测验", 90,
                now.minusHours(1), now.plusHours(2), new BigDecimal("60"), t1.getId(),
                Arrays.asList(c1.getId(), c2.getId()));
        examQuestion(exam1.getId(), jq1.getId(), 5);
        examQuestion(exam1.getId(), jq2.getId(), 5);
        examQuestion(exam1.getId(), jq3.getId(), 5);
        examQuestion(exam1.getId(), jq4.getId(), 5);
        examQuestion(exam1.getId(), jq5.getId(), 5);
        examQuestion(exam1.getId(), jq6.getId(), 5);
        examQuestion(exam1.getId(), jq7.getId(), 5);
        examQuestion(exam1.getId(), jq9.getId(), 5);
        examQuestion(exam1.getId(), jq10.getId(), 5);
        examQuestion(exam1.getId(), jq12.getId(), 15);

        Exam exam2 = exam(dbCourse.getId(), "数据库原理期末测验", 60,
                now.minusDays(3), now.minusDays(1), new BigDecimal("40"), t2.getId(),
                Arrays.asList(c3.getId(), c4.getId()));
        examQuestion(exam2.getId(), dq1.getId(), 4);
        examQuestion(exam2.getId(), dq2.getId(), 4);
        examQuestion(exam2.getId(), dq3.getId(), 4);
        examQuestion(exam2.getId(), dq4.getId(), 4);
        examQuestion(exam2.getId(), dq6.getId(), 4);
        examQuestion(exam2.getId(), dq7.getId(), 4);
        examQuestion(exam2.getId(), dq8.getId(), 16);

        // 考试记录1(进行中, 已提交待批主观题)
        examRecord(exam1.getId(), stu1.get(0).getId(),
                answers(q(jq1.getId(), "A", true, 5), q(jq2.getId(), "D", false, 0),
                        q(jq3.getId(), "D", true, 5), q(jq4.getId(), "A", false, 0),
                        q(jq5.getId(), "C", true, 5), q(jq6.getId(), "正确", false, 0),
                        q(jq7.getId(), "正确", true, 5), q(jq9.getId(), "class", true, 5),
                        q(jq10.getId(), "interface", true, 5),
                        s(jq12.getId(), "重载是同一个类中方法名相同参数不同；重写是子类覆盖父类方法，运行时多态。")),
                "25", "SUBMITTED", now.minusMinutes(40), now.minusMinutes(20), null);
        examRecord(exam1.getId(), stu1.get(1).getId(),
                answers(q(jq1.getId(), "A", true, 5), q(jq2.getId(), "C", true, 5),
                        q(jq3.getId(), "D", true, 5), q(jq4.getId(), "B", true, 5),
                        q(jq5.getId(), "C", true, 5), q(jq6.getId(), "错误", true, 5),
                        q(jq7.getId(), "正确", true, 5), q(jq9.getId(), "class", true, 5),
                        q(jq10.getId(), "interface", true, 5),
                        s(jq12.getId(), "重载发生在同一个类中，参数列表不同；重写发生在父子类之间，方法签名相同。")),
                "45", "SUBMITTED", now.minusMinutes(30), now.minusMinutes(10), null);

        // 考试记录2(已结束, 已批改) -- 用于成绩分析
        double[] finals = {95, 88, 76, 68, 59, 82, 91, 45, 73, 85};
        List<User> dbStudents = new ArrayList<>();
        dbStudents.addAll(stu3);
        dbStudents.addAll(stu4);
        for (int i = 0; i < Math.min(finals.length, dbStudents.size()); i++) {
            User st = dbStudents.get(i);
            boolean c1ok = i % 3 != 0;
            boolean c2ok = i % 2 == 0;
            boolean c3ok = i % 4 != 0;
            boolean c4ok = i % 3 == 0;
            boolean c5ok = i % 2 != 0;
            boolean c6ok = i % 5 != 0;
            double obj = (c1ok ? 4 : 0) + (c2ok ? 4 : 0) + (c3ok ? 4 : 0) + (c4ok ? 4 : 0)
                    + (c5ok ? 4 : 0) + (c6ok ? 4 : 0);
            int subj = (int) (finals[i] - obj);
            examRecord(exam2.getId(), st.getId(),
                    answers(q(dq1.getId(), c1ok ? "A" : "B", c1ok, c1ok ? 4 : 0),
                            q(dq2.getId(), c2ok ? "A" : "C", c2ok, c2ok ? 4 : 0),
                            q(dq3.getId(), c3ok ? "B" : "A", c3ok, c3ok ? 4 : 0),
                            q(dq4.getId(), c4ok ? "A" : "C", c4ok, c4ok ? 4 : 0),
                            q(dq6.getId(), c5ok ? "正确" : "错误", c5ok, c5ok ? 4 : 0),
                            q(dq7.getId(), c6ok ? "错误" : "正确", c6ok, c6ok ? 4 : 0),
                            scored(dq8.getId(), "内连接只返回匹配行，外连接保留一侧全部行。", subj)),
                    String.valueOf((int) obj), "GRADED", now.minusDays(2), now.minusDays(2).plusMinutes(40),
                    String.valueOf(finals[i]));
        }

        // ===== 实验 =====
        Experiment exp1 = experiment(javaCourse.getId(), "实验一：两数之和",
                "<p>从标准输入读取两个整数，输出它们的和。</p><p><b>输入格式</b>：一行两个整数，空格分隔。</p>"
                        + "<p><b>输出格式</b>：一个整数，表示两数之和。</p>",
                "import java.util.Scanner;\n\npublic class Main {\n    public static void main(String[] args) {\n"
                        + "        Scanner sc = new Scanner(System.in);\n        // TODO: 读取两个整数并输出它们的和\n"
                        + "    }\n}",
                "[{\"input\":\"2 3\",\"expected\":\"5\"},{\"input\":\"10 20\",\"expected\":\"30\"},"
                        + "{\"input\":\"-5 5\",\"expected\":\"0\"}]",
                5000, t1.getId());
        link(javaCourse.getId(), jp1.getId(), "experiment", exp1.getId());

        Experiment exp2 = experiment(javaCourse.getId(), "实验二：计算阶乘",
                "<p>从标准输入读取一个非负整数n，输出n的阶乘(n!)。</p>",
                "import java.util.Scanner;\n\npublic class Main {\n    public static void main(String[] args) {\n"
                        + "        Scanner sc = new Scanner(System.in);\n        // TODO: 计算阶乘并输出\n"
                        + "    }\n}",
                "[{\"input\":\"5\",\"expected\":\"120\"},{\"input\":\"0\",\"expected\":\"1\"},"
                        + "{\"input\":\"10\",\"expected\":\"3628800\"}]",
                5000, t1.getId());
        link(javaCourse.getId(), jp2.getId(), "experiment", exp2.getId());

        expSubmit(exp1.getId(), stu1.get(0).getId(),
                "import java.util.Scanner;\npublic class Main {\n    public static void main(String[] args) {\n"
                        + "        Scanner sc = new Scanner(System.in);\n        int a = sc.nextInt();\n"
                        + "        int b = sc.nextInt();\n        System.out.println(a + b);\n    }\n}",
                "{\"compileOk\":true,\"status\":\"PASS\",\"passed\":3,\"total\":3,\"score\":100}",
                "100", "PASS");
        expSubmit(exp1.getId(), stu1.get(2).getId(),
                "import java.util.Scanner;\npublic class Main {\n    public static void main(String[] args) {\n"
                        + "        Scanner sc = new Scanner(System.in;\n    }\n}",
                "{\"compileOk\":false,\"status\":\"COMPILE_ERROR\",\"score\":0}",
                "0", "COMPILE_ERROR");

        // ===== AI会话示例 =====
        AiSession aiSession = new AiSession();
        aiSession.setStudentId(stu1.get(0).getId());
        aiSession.setTitle("请教作业一的问题");
        aiSession.setCourseId(javaCourse.getId());
        aiSessionMapper.insert(aiSession);
        AiMessage am1 = new AiMessage();
        am1.setSessionId(aiSession.getId());
        am1.setRole("user");
        am1.setContent("帮我解析一下作业一");
        aiMessageMapper.insert(am1);
        AiMessage am2 = new AiMessage();
        am2.setSessionId(aiSession.getId());
        am2.setRole("assistant");
        am2.setContent("📚 作业解析：作业一：Java基础编程练习\n\n"
                + "【涉及知识点】\n· 基本语法与数据类型\n· 运算符与流程控制\n\n"
                + "【解题思路建议】\n1. 先通读作业要求，明确输入输出或交付物；\n2. 拆解问题为若干子问题逐个击破；\n3. 完成初稿后自查边界情况。");
        aiMessageMapper.insert(am2);

        log.info("演示数据初始化完成：管理员1 教师2 学生40 课程2 班级4 题目25 作业3 考试2 实验2");
    }

    // ================= 辅助方法 =================

    private User user(String username, String password, String realName, String role, String studentNo) {
        User u = new User();
        u.setUsername(username);
        u.setPassword(authService.encode(password));
        u.setRealName(realName);
        u.setRole(role);
        u.setStudentNo(studentNo);
        u.setStatus(1);
        userMapper.insert(u);
        return u;
    }

    private List<User> students(String noPrefix, Clazz clazz, String[] names) {
        List<User> list = new ArrayList<>();
        for (int i = 0; i < names.length; i++) {
            String no = noPrefix + String.format("%02d", i + 1);
            User u = user(no, "123456", names[i], "STUDENT", no);
            ClassStudent cs = new ClassStudent();
            cs.setClassId(clazz.getId());
            cs.setStudentId(u.getId());
            classStudentMapper.insert(cs);
            list.add(u);
        }
        return list;
    }

    private Clazz clazz(String name, String grade, String major, Long headTeacherId) {
        Clazz c = new Clazz();
        c.setName(name);
        c.setGrade(grade);
        c.setMajor(major);
        c.setHeadTeacherId(headTeacherId);
        clazzMapper.insert(c);
        return c;
    }

    private Course course(String name, String code, Long teacherId, String intro, String outline) {
        Course c = new Course();
        c.setName(name);
        c.setCode(code);
        c.setTeacherId(teacherId);
        c.setIntro(intro);
        c.setOutline(outline);
        c.setStatus("OPEN");
        courseMapper.insert(c);
        return c;
    }

    private void linkCourseClass(Long courseId, Long classId) {
        CourseClass cc = new CourseClass();
        cc.setCourseId(courseId);
        cc.setClassId(classId);
        courseClassMapper.insert(cc);
    }

    private QuestionType qtype(Long courseId, String name, String description) {
        QuestionType t = new QuestionType();
        t.setCourseId(courseId);
        t.setName(name);
        t.setDescription(description);
        questionTypeMapper.insert(t);
        return t;
    }

    private Question question(Long courseId, Long typeId, String stem, String options, String answer,
                              String analysis, int difficulty) {
        Question q = new Question();
        q.setCourseId(courseId);
        q.setTypeId(typeId);
        q.setStem(stem);
        q.setOptions(options);
        q.setAnswer(answer);
        q.setAnalysis(analysis);
        q.setDifficulty(difficulty);
        q.setCreatedBy(1L);
        questionMapper.insert(q);
        return q;
    }

    private String opts(String... options) {
        try {
            return MAPPER.writeValueAsString(Arrays.asList(options));
        } catch (Exception e) {
            return "[]";
        }
    }

    private KnowledgeChapter chapter(Long courseId, String name, String desc, int sortNo) {
        KnowledgeChapter c = new KnowledgeChapter();
        c.setCourseId(courseId);
        c.setName(name);
        c.setDescription(desc);
        c.setSortNo(sortNo);
        chapterMapper.insert(c);
        return c;
    }

    private KnowledgePoint point(Long courseId, Long chapterId, String name, String desc, int sortNo) {
        KnowledgePoint p = new KnowledgePoint();
        p.setCourseId(courseId);
        p.setChapterId(chapterId);
        p.setName(name);
        p.setDescription(desc);
        p.setSortNo(sortNo);
        pointMapper.insert(p);
        return p;
    }

    private void link(Long courseId, Long kpId, String sourceType, Long sourceId) {
        PointLink pl = new PointLink();
        pl.setCourseId(courseId);
        pl.setKpId(kpId);
        pl.setSourceType(sourceType);
        pl.setSourceId(sourceId);
        pointLinkMapper.insert(pl);
    }

    private Homework homework(Long courseId, Long classId, String title, String content,
                              LocalDateTime start, LocalDateTime deadline, Long createdBy) {
        Homework h = new Homework();
        h.setCourseId(courseId);
        h.setClassId(classId);
        h.setTitle(title);
        h.setContent(content);
        h.setStartTime(start);
        h.setDeadline(deadline);
        h.setCreatedBy(createdBy);
        homeworkMapper.insert(h);
        return h;
    }

    private void hwSubmit(Long homeworkId, Long studentId, String content, String score, String comment,
                          LocalDateTime submitTime) {
        HomeworkSubmission s = new HomeworkSubmission();
        s.setHomeworkId(homeworkId);
        s.setStudentId(studentId);
        s.setContent(content);
        s.setScore(score == null ? null : new BigDecimal(score));
        s.setComment(comment);
        s.setSubmitTime(submitTime);
        s.setGradeTime(score == null ? null : submitTime.plusHours(2));
        homeworkSubmissionMapper.insert(s);
    }

    private Exam exam(Long courseId, String title, int duration, LocalDateTime start, LocalDateTime end,
                      BigDecimal totalScore, Long createdBy, List<Long> classIds) {
        Exam e = new Exam();
        e.setCourseId(courseId);
        e.setTitle(title);
        e.setDuration(duration);
        e.setStartTime(start);
        e.setEndTime(end);
        e.setTotalScore(totalScore);
        e.setCreatedBy(createdBy);
        examMapper.insert(e);
        for (Long cid : classIds) {
            ExamClass ec = new ExamClass();
            ec.setExamId(e.getId());
            ec.setClassId(cid);
            examClassMapper.insert(ec);
        }
        return e;
    }

    private void examQuestion(Long examId, Long questionId, int score) {
        ExamQuestion eq = new ExamQuestion();
        eq.setExamId(examId);
        eq.setQuestionId(questionId);
        eq.setScore(new BigDecimal(score));
        examQuestionMapper.insert(eq);
    }

    private Experiment experiment(Long courseId, String title, String desc, String starterCode,
                                  String testCases, int timeLimit, Long createdBy) {
        Experiment e = new Experiment();
        e.setCourseId(courseId);
        e.setTitle(title);
        e.setDescription(desc);
        e.setLanguage("java");
        e.setStarterCode(starterCode);
        e.setTestCases(testCases);
        e.setTimeLimitMs(timeLimit);
        e.setCreatedBy(createdBy);
        experimentMapper.insert(e);
        return e;
    }

    private void expSubmit(Long experimentId, Long studentId, String code, String result,
                           String score, String status) {
        ExperimentSubmission s = new ExperimentSubmission();
        s.setExperimentId(experimentId);
        s.setStudentId(studentId);
        s.setCode(code);
        s.setResult(result);
        s.setScore(new BigDecimal(score));
        s.setStatus(status);
        s.setSubmitTime(LocalDateTime.now());
        experimentSubmissionMapper.insert(s);
    }

    private Map<String, Object> q(Long questionId, String answer, boolean correct, int score) {
        Map<String, Object> m = new HashMap<>();
        m.put("questionId", questionId);
        m.put("answer", answer);
        m.put("auto", true);
        m.put("correct", correct);
        m.put("score", score);
        return m;
    }

    private Map<String, Object> s(Long questionId, String answer) {
        Map<String, Object> m = new HashMap<>();
        m.put("questionId", questionId);
        m.put("answer", answer);
        m.put("auto", false);
        return m;
    }

    private Map<String, Object> scored(Long questionId, String answer, int score) {
        Map<String, Object> m = new HashMap<>();
        m.put("questionId", questionId);
        m.put("answer", answer);
        m.put("auto", false);
        m.put("score", score);
        return m;
    }

    private String answers(Map<String, Object>... items) {
        try {
            return MAPPER.writeValueAsString(Arrays.asList(items));
        } catch (Exception e) {
            return "[]";
        }
    }

    private void examRecord(Long examId, Long studentId, String answers, String objectiveScore,
                            String status, LocalDateTime start, LocalDateTime submit, String finalScore) {
        ExamRecord r = new ExamRecord();
        r.setExamId(examId);
        r.setStudentId(studentId);
        r.setAnswers(answers);
        r.setObjectiveScore(new BigDecimal(objectiveScore));
        r.setFinalScore(finalScore == null ? null : new BigDecimal(finalScore));
        r.setStatus(status);
        r.setStartTime(start);
        r.setSubmitTime(submit);
        examRecordMapper.insert(r);
    }
}
