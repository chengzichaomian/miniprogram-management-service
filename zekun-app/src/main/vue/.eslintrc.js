/**
 * 依赖 eslint 依赖
 *
 * 参考：

 *
 * 这里面未包含的规则如下：
 *   1. 正式交付给客户的代码不应包含 TODO/FIXME 注释 -- 交付代码会压缩移除注释，可以保留
 *   2. 排版格式相关规则，可以通过 Prettier 保证：15、16、建议16
 *   3. 建议15, 拖尾逗号有争议，暂不纳入规则
 *   4. 建议58, 模块化场景，不会存在暴露到全局作用域的场景
 */

module.exports = {
  parserOptions: {
    ecmaVersion: 2018,
    sourceType: 'module',
    ecmaFeatures: {
      // 不允许 return 语句出现在 global 环境下
      globalReturn: false,
      // 开启全局 script 模式
      impliedStrict: true
    },
    // 即使没有 babelrc 配置文件，也使用 babel-eslint 来解析
    requireConfigFile: false,
    // 要求 import export 语句出现在模块的顶层
    allowImportExportEverywhere: false
  },
  env: {
    browser: true,
    node: true,
    es6: true
  },
  globals: {},
  root: true,
  rules: {
    /**
     * 规则42：setter 必须有对应的 getter，getter 可以没有对应的 setter
     */
    'accessor-pairs': 'error',

    /**
     * 建议14	数组的括号内不要有空格
     */
    'array-bracket-spacing': ['warn', 'never'],

    /**
     * 数组的方法除了 forEach 之外，回调函数必须有返回值
     */
    'array-callback-return': 'error',

    /**
     * 规则17	花括号 { 和语句在同一行
     */
    'brace-style': 'error',

    /**
     * 建议13	单行的{}内侧要有空格
     */
    'block-spacing': 'warn',

    /**
     * 前端规范规则20	给if、for、do、while等语句的执行体加花括号 {}
     */
    curly: 'error',

    /**
     * 规则2: 方法的命名用动词、动宾结构， 并遵循驼峰风格
     * 规则3: 变量名遵循驼峰风格
     */
    camelcase: 'error',

    /**
     * 禁止函数的循环复杂度超过 20
     */
    complexity: ['error', 20],

    /**
     * 前端规范建议17	强制在逗号之后使用空格
     */
    'comma-spacing': ['warn', { before: false, after: true }],

    /**
     * constructor 中必须有 super
     */
    'constructor-super': 'error',

    /**
     * switch 语句必须有 default
     */
    'default-case': 'error',

    /**
     * 有默认值的参数必须放在函数参数的末尾
     */
    'default-param-last': 'error',

    /**
     * 规则41	使用点号来访问对象的属性，只有属性是动态的时候使用 []
     */
    'dot-notation': 'error',

    /**
     * 建议44	判断相等时使用 === 和 !== ，而不是 == 和 !=
     */
    eqeqeq: 'warn',

    /**
     * 禁止方向错误的 for 循环
     */
    'for-direction': 'error',

    /**
     * 函数赋值给变量的时候，函数名必须与变量名一致
     */
    'func-name-matching': [
      'error',
      'always',
      {
        includeCommonJSModuleExports: false
      }
    ],

    /**
     * 规则18 关键字周围空格的一致性
     */
    'func-call-spacing': 'error',

    /**
     * 规则18	关键字周围空格的一致性
     */
    'keyword-spacing': ['warn', { before: true, after: true }],

    /**
     * 规则18 关键字周围空格的一致性
     *
     * 禁止分号之前有空格，强制分号后有空格
     */
    'semi-spacing': 'error',

    /**
     * getter 必须有返回值，并且禁止返回空
     */
    'getter-return': 'error',

    /**
     * setter 和 getter 必须写在一起
     */
    'grouped-accessor-pairs': 'error',

    /**
     * for in 内部必须有 hasOwnProperty
     */
    'guard-for-in': 'error',

    /**
     * 代码块嵌套的深度禁止超过 4 层
     */
    'max-depth': ['error', 4],

    /**
     * 回调函数嵌套禁止超过 4 层，多了请用 async await 替代
     */
    'max-nested-callbacks': ['error', 4],

    /**
     * 函数的参数禁止超过 5 个
     */
    'max-params': ['error', 5],

    /**
     * 规则28	不要把方法的入参当作工作变量/临时变量
     */
    'no-param-reassign': 'error',

    /**
     * 规则54	不要多次import同一个模块
     */
    'no-duplicate-imports': 'error',

    /**
     * 规则57 禁止省略小数点后的0
     */
    'no-floating-decimal': 'error',

    /**
     * 规则29	不要使用 arguments，可以选择 rest 语法替代
     */
    'prefer-rest-params': 'error',

    /**
     * 规则30	用到匿名函数时优先使用箭头函数（或 Function#bind），别保存 this 的引用
     */
    'prefer-arrow-callback': 'error',

    /**
     * 规则31	箭头函数的简写
     */
    'arrow-body-style': ['warn', 'as-needed'],

    /**
     * 规则32	要求使用一致的 return 语句
     */
    'consistent-return': 'error',

    /**
     * 前端规范建议18	控制文件的长度，最好不要超过2000行
     */
    'max-lines': [
      'error',
      {
        max: 2000,
        skipBlankLines: true,
        skipComments: true
      }
    ],

    /**
     * 建议20 方法长度不超过 50 行
     */
    'max-lines-per-function': ['warn', 50],

    /**
     * 前端规范规则9  一般单行注释用 //，块注释用 /* ，文档注释用 /**
     */
    'multiline-comment-style': 'error',

    /**
     * 规则19: 禁止出现多个连续空格
     */
    'no-multi-spaces': [
      'warn',
      {
        ignoreEOLComments: true
      }
    ],

    /**
     * 建议46	不要使用否定表达式
     */
    'no-negated-condition': 'warn',

    /**
     * 规则25	禁止连续赋值
     */
    'no-multi-assign': 'error',

    /**
     * 规则23	要求使用 const 或 let而不是 var（ECMAScript 6）
     */
    'no-var': 'error',

    /**
     * 规则10	注释应与其描述代码位置相邻，放在所注释代码上方，并与代码采用同样缩进
     */
    'line-comment-position': ['error', { position: 'above' }],

    /**
     * 前端规范规则11	注释和上面代码块要有空行，// 和注释内容之间要有一个空格
     */
    'lines-around-comment': [
      'error',
      {
        beforeBlockComment: true,
        allowBlockStart: true,
        allowObjectStart: true,
        allowArrayStart: true,
        allowClassStart: true
      }
    ],

    /**
     * 前端规范建议10	class成员之间、代码块之间使用空行分隔
     */
    'lines-between-class-members': ['warn', 'always'],

    /**
     * 前端规范建议12	不要使用连续空行
     */
    'no-multiple-empty-lines': [
      'error',
      {
        max: 1,
        maxBOF: 0,
        maxEOF: 0
      }
    ],

    /**
     * 规则1: 构造器、类采用首字母大写的驼峰命名法
     */
    'new-cap': [
      'error',
      {
        newIsCap: true,
        capIsNew: false,
        properties: true
      }
    ],

    /**
     * 规则63 禁止使用 alert
     */
    'no-alert': 'error',

    /**
     * 禁止使用 Array 构造函数时传入的参数超过一个
     */
    'no-array-constructor': 'error',

    /**
     * 禁止将 async 函数做为 new Promise 的回调函数
     */
    'no-async-promise-executor': 'error',

    /**
     * 禁止直接使用 Buffer
     */
    'no-buffer-constructor': 'error',

    /**
     * 禁止使用 caller 或 callee
     */
    'no-caller': 'error',

    /**
     * switch 的 case 内有变量定义的时候，必须使用大括号将 case 内变成一个代码块
     */
    'no-case-declarations': 'error',

    /**
     * 禁止对已定义的 class 重新赋值
     */
    'no-class-assign': 'error',

    /**
     * 禁止与负零进行比较
     */
    'no-compare-neg-zero': 'error',

    /**
     * 禁止在测试表达式中使用赋值语句，除非这个赋值语句被括号包起来了
     */
    'no-cond-assign': ['error', 'except-parens'],

    /**
     * 禁止使用 console
     */
    'no-console': ['error', { allow: ['warn', 'error'] }],

    /**
     * 禁止对使用 const 定义的常量重新赋值
     */
    'no-const-assign': 'error',

    /**
     * 禁止将常量作为分支条件判断中的测试表达式，但允许作为循环条件判断中的测试表达式
     */
    'no-constant-condition': [
      'error',
      {
        checkLoops: false
      }
    ],

    /**
     * 禁止在构造函数中返回值
     */
    'no-constructor-return': 'error',

    /**
     * 禁止在正则表达式中出现 Ctrl 键的 ASCII 表示，即禁止使用 /\x1f/
     */
    'no-control-regex': 'error',

    /**
     * 规则64 禁止使用 debugger
     */
    'no-debugger': 'error',

    /**
     * 禁止对一个变量使用 delete
     * delete主要用于删除对象属性
     */
    'no-delete-var': 'error',

    /**
     * 禁止重复定义类的成员
     */
    'no-dupe-class-members': 'error',

    /**
     * 禁止 if else 的条件判断中出现重复的条件
     */
    'no-dupe-else-if': 'error',

    /**
     * 禁止在对象字面量中出现重复的键名
     */
    'no-dupe-keys': 'error',

    /**
     * 禁止在 switch 语句中出现重复测试表达式的 case
     */
    'no-duplicate-case': 'error',

    /**
     * 禁止出现空代码块，允许 catch 为空代码块
     */
    'no-empty': [
      'error',
      {
        allowEmptyCatch: true
      }
    ],

    /**
     * 禁止在正则表达式中使用空的字符集 []
     */
    'no-empty-character-class': 'error',

    /**
     * 禁止解构赋值中出现空 {} 或 []
     */
    'no-empty-pattern': 'error',

    /**
     * 禁止使用 foo == null，必须使用 foo === null
     */
    'no-eq-null': 'error',

    /**
     * 前端规范原则8	禁止使用eval()
     */
    'no-eval': 'error',

    /**
     * 禁止将 catch 的第一个参数 error 重新赋值
     */
    'no-ex-assign': 'error',

    /**
     * 安全编程规范 规则3.7 禁止修改原生对象
     */
    'no-extend-native': 'error',

    /**
     * 禁止出现没必要的 bind
     */
    'no-extra-bind': 'error',

    /**
     * 禁止不必要的布尔类型转换
     */
    'no-extra-boolean-cast': 'error',

    /**
     * switch 的 case 内必须有 break, return 或 throw，空的 case 除外
     */
    'no-fallthrough': 'error',

    /**
     * 禁止将一个函数声明重新赋值
     */
    'no-func-assign': 'error',

    /**
     * 禁止对全局变量赋值
     */
    'no-global-assign': 'error',

    /**
     * 规则65 禁止使用 ~+ 等难以理解的类型转换，仅允许使用 !!
     */
    'no-implicit-coercion': [
      'error',
      {
        allow: ['!!']
      }
    ],

    /**
     * 前端规范原则9 禁止使用隐式的 eval
     */
    'no-implied-eval': 'error',

    /**
     * 禁止对导入的模块进行赋值
     */
    'no-import-assign': 'error',

    /**
     * 安全编程规范: 规则3.2 禁止在 if 代码块内出现函数声明
     */
    'no-inner-declarations': ['error', 'both'],

    /**
     * 禁止在 RegExp 构造函数中出现非法的正则表达式
     */
    'no-invalid-regexp': 'error',

    /**
     * 安全编程规范: 规则3.5 this仅可以再对象构造函数、方法、闭包中使用
     */
    'no-invalid-this': 'error',

    /**
     * 禁止使用特殊空白符（比如全角空格），除非是出现在字符串、正则表达式或模版字符串中
     */
    'no-irregular-whitespace': [
      'error',
      {
        skipStrings: true,
        skipComments: false,
        skipRegExps: true,
        skipTemplates: true
      }
    ],

    /**
     * 禁止使用 __iterator__
     * @reason __iterator__ 是一个已废弃的属性
     * 使用 [Symbol.iterator] 替代它
     */
    'no-iterator': 'error',

    /**
     * 禁止使用 label
     */
    'no-labels': 'error',

    /**
     * 禁止使用没必要的 {} 作为代码块
     */
    'no-lone-blocks': 'error',

    /**
     * 禁止正则表达式中使用肉眼无法区分的特殊字符
     * @reason 某些特殊字符很难看出差异，最好不要在正则中使用
     */
    'no-misleading-character-class': 'error',

    /**
     * 禁止使用 \ 来换行字符串
     */
    'no-multi-str': 'error',

    /**
     * 规则3.10 禁止使用 new Function
     */
    'no-new-func': 'error',

    /**
     * 禁止直接 new Object
     */
    'no-new-object': 'error',

    /**
     * 禁止直接 new require('foo')
     */
    'no-new-require': 'error',

    /**
     * 禁止使用 new 来生成 Symbol
     */
    'no-new-symbol': 'error',

    /**
     * 禁止使用 new 来生成 String, Number 或 Boolean
     */
    'no-new-wrappers': 'error',

    /**
     * 禁止将 Math, JSON 或 Reflect 直接作为函数调用
     */
    'no-obj-calls': 'error',

    /**
     * 禁止对 __dirname 或 __filename 使用字符串连接
     * @reason 不同平台下的路径符号不一致，建议使用 path 处理平台差异性
     */
    'no-path-concat': 'error',

    /**
     * 安全编程规范 规则3.9 禁止使用 __proto__, 使用 Object.getPrototypeOf 替代
     */
    'no-proto': 'error',

    /**
     * 禁止使用 hasOwnProperty, isPrototypeOf 或 propertyIsEnumerable
     * 可以通过 Object.prototype.xxx 来调用
     */
    'no-prototype-builtins': 'error',

    /**
     * 禁止在正则表达式中出现连续的空格
     */
    'no-regex-spaces': 'error',

    /**
     * 禁止在 return 语句里赋值
     */
    'no-return-assign': ['error', 'always'],

    /**
     * 禁止将自己赋值给自己
     */
    'no-self-assign': 'error',

    /**
     * 禁止将自己与自己比较
     */
    'no-self-compare': 'error',

    /**
     * 禁止使用逗号操作符
     */
    'no-sequences': 'error',

    /**
     * 禁止 setter 有返回值
     */
    'no-setter-return': 'error',

    /**
     * 建议25	禁止变量声明覆盖外层作用域的变量
     */
    'no-shadow': 'error',

    /**
     * 禁止使用保留字作为变量名
     */
    'no-shadow-restricted-names': 'error',

    /**
     * 禁止在数组中出现连续的逗号
     */
    'no-sparse-arrays': 'error',

    /**
     * 禁止在普通字符串中出现模版字符串里的变量形式
     */
    'no-template-curly-in-string': 'error',

    /**
     * 禁止在 super 被调用之前使用 this 或 super
     */
    'no-this-before-super': 'error',

    /**
     * 建议64 禁止 throw 字面量，必须 throw 一个 Error 对象
     */
    'no-throw-literal': 'error',

    /**
     * 禁止使用未定义的变量
     */
    'no-undef': 'error',

    /**
     * 禁止将 undefined 赋值给变量
     */
    'no-undef-init': 'warn',

    /**
     * 循环内必须对循环条件中的变量有修改
     */
    'no-unmodified-loop-condition': 'error',

    /**
     * 禁止在 return, throw, break 或 continue 之后还有代码
     */
    'no-unreachable': 'error',

    /**
     * 禁止在 in 或 instanceof 操作符的左侧变量前使用感叹号
     */
    'no-unsafe-negation': 'error',

    /**
     * 禁止无用的表达式
     */
    'no-unused-expressions': [
      'error',
      {
        allowShortCircuit: true,
        allowTernary: true,
        allowTaggedTemplates: true
      }
    ],

    /**
     * 已定义的变量必须使用
     */
    'no-unused-vars': [
      'error',
      {
        vars: 'all',
        args: 'all',
        ignoreRestSiblings: false,
        caughtErrors: 'none'
      }
    ],

    /**
     * 变量必须先定义后使用
     */
    'no-use-before-define': [
      'error',
      {
        variables: false,
        functions: false,
        classes: false
      }
    ],

    /**
     * 禁止出现没必要的 call 或 apply
     */
    'no-useless-call': 'error',

    /**
     * 禁止在 catch 中仅仅只是把错误 throw 出去
     */
    'no-useless-catch': 'error',

    /**
     * 禁止出现没必要的计算键名
     */
    'no-useless-computed-key': 'error',

    /**
     * 禁止出现没必要的字符串连接
     */
    'no-useless-concat': 'error',

    /**
     * 禁止出现没必要的 constructor
     */
    'no-useless-constructor': 'error',

    /**
     * 禁止解构赋值时出现同样名字的的重命名，比如 let { foo: foo } = bar;
     */
    'no-useless-rename': 'error',

    /**
     * 禁止使用 with
     */
    'no-with': 'error',

    /**
     * 规则66	禁止多余的 return 语句
     */
    'no-useless-return': 'error',

    /**
     * 规则61	禁止在 finally 语句块中出现控制流语句
     */
    'no-unsafe-finally': 'error',

    /**
     * 规则62	禁用不必要的 return await
     */
    'no-return-await': 'error',

    /**
     * 使用 a = {b} 而不是 a = {b: b}
     */
    'object-shorthand': 'warn',

    /**
     * 禁止变量申明时用逗号一次申明多个
     */
    'one-var': ['error', 'never'],

    /**
     * 申明后不再被修改的变量必须使用 const 来申明
     */
    'prefer-const': 'error',

    /**
     * 建议使用解构赋值
     */
    'prefer-destructuring': 'warn',

    /**
     * 必须使用 ... 而不是 Object.assign，除非 Object.assign 的第一个参数是一个变量
     */
    'prefer-object-spread': 'error',

    /**
     * 建议65 和 安全建议4.3 Promise 的 reject 中必须传入 Error 对象，而不是字面量
     */
    'prefer-promise-reject-errors': 'warn',

    /**
     * 优先使用正则表达式字面量，而不是 RegExp 构造函数
     */
    'prefer-regex-literals': 'error',

    /**
     * 必须使用模版字符串而不是字符串连接
     */
    'prefer-template': 'warn',

    /**
     * generator 函数内必须有 yield
     */
    'require-yield': 'error',

    /**
     * 规则58	要求调用 isNaN() 检查 NaN
     */
    'use-isnan': 'error',

    /**
     * 导入必须按规则排序
     * 前端规范建议 60 建议顺序为 内置模块、外部模块、内部模块
     */
    'sort-imports': 'warn',

    /**
     * 建议65	在ECMAscript 5，建议函数内部使用 “use strict”
     */
    strict: 'error',

    /**
     * 创建 Symbol 时必须传入参数
     */
    'symbol-description': 'error',

    'space-before-blocks': 'error',

    /**
     * 规则18 关键字周围空格的一致性
     */
    'space-before-function-paren': ['error', 'never'],

    /**
     * typeof 表达式比较的对象必须是 'undefined', 'object', 'boolean', 'number', 'string', 'function', 'symbol', 或 'bigint'
     */
    'valid-typeof': 'error',

    /**
     * 建议68	var声明会被提升至该作用域的顶部，所以变量声明应该在作用域顶部
     */
    'vars-on-top': 'warn',

    /**
     * 必须使用 if (foo === 5) 而不是 if (5 === foo)
     */
    yoda: [
      'error',
      'never',
      {
        onlyEquality: true
      }
    ]
  }
}
