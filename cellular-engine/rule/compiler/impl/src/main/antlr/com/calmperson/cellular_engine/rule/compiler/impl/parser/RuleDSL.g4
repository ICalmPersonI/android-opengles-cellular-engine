grammar RuleDSL;

parse
    : structSection
      definitionsSection
      statesSection
      outputSection
      colorSchemeSection
      EOF
    ;

// ============================================================
// STRUCT
// ============================================================

structSection
    : STRUCT COLON structField*
    ;

structField
    : identifier COLON UINT LPAREN INT RPAREN SEMI
    ;


// ============================================================
// DEFINITIONS
// ============================================================

definitionsSection
    : DEFINITIONS COLON definition*
    ;

definition
    : identifier COLON definitionBody
    ;

definitionBody
    : expr SEMI
    | caseClause+ defaultClause
    ;


// ============================================================
// STATES
// ============================================================

statesSection
    : STATES COLON statesDefinition*
    ;

statesDefinition
    : identifier COLON statesField+
    ;

statesField
    : identifier ASSIGN statesFieldBody
    ;

statesFieldBody
    : expr SEMI
    | caseClause+ defaultClause
    ;


// ============================================================
// OUTPUT
// ============================================================

outputSection
    : OUTPUT COLON outputBody
    ;

outputBody
    : identifier SEMI
    | outputCase+ defaultOutput
    ;


// ============================================================
// CASES
// ============================================================

caseClause
    : expr ARROW expr SEMI
    ;

defaultClause
    : DEFAULT ARROW expr SEMI
    ;

outputCase
    : expr ARROW identifier SEMI
    ;

defaultOutput
    : DEFAULT ARROW identifier SEMI
    ;


// ============================================================
// COLOR_SCHEME
// ============================================================

// ============================================================
// COLOR_SCHEME
// ============================================================

colorSchemeSection
    : COLOR_SCHEME COLON colorSchemeStatement*
    ;

colorSchemeStatement
    : colorAccess ASSIGN colorValue SEMI
    | colorAccess DOT fillCall SEMI
    | colorAccess DOT gradientCall SEMI
    | colorAccess DOT randomColorsCall SEMI
    ;

colorAccess
    : COLORS index*
    ;

index
    : LBRACK INT RBRACK
    ;

fillCall
    : FILL LPAREN colorValue RPAREN
    ;

gradientCall
    : GRADIENT LPAREN colorValue (COMMA colorValue)+ RPAREN
    ;

randomColorsCall
    : RANDOM_COLORS LPAREN INT RPAREN
    ;

colorValue
    : COLOR
    ;


// ============================================================
// EXPRESSION
// ============================================================

expr
    : expr DOT identifier                         # MemberAccessExpr
    | identifier LPAREN exprList? RPAREN          # CallExpr
    | NOT expr                                    # LogicalNotExpr
    | LPAREN expr RPAREN                          # ParensExpr
    | expr (MUL | DIV | MOD) expr                 # MulDivExpr
    | expr (PLUS | MINUS) expr                    # AddSubExpr
    | expr (SHIFT_LEFT | SHIFT_RIGHT) expr        # ShiftExpr
    | expr (LT | LTE | GT | GTE) expr             # RelationalExpr
    | expr (EQ | NEQ) expr                        # EqualityExpr
    | expr BIT_AND expr                           # BitwiseAndExpr
    | expr BIT_XOR expr                           # BitwiseXorExpr
    | expr BIT_OR expr                            # BitwiseOrExpr
    | expr LOGICAL_AND expr                       # LogicalAndExpr
    | expr LOGICAL_OR expr                        # LogicalOrExpr
    | INT                                         # IntExpr
    | identifier                                  # IdExpr
    ;

exprList
    : expr (COMMA expr)*
    ;


// ============================================================
// IDENTIFIER
// ============================================================

identifier
    : ID
    ;


// ============================================================
// LEXER
// ============================================================

STRUCT        : 'struct';
DEFINITIONS   : 'definitions';
STATES        : 'states';
OUTPUT        : 'output';
UINT          : 'uint';
DEFAULT       : 'default';

COLOR_SCHEME  : 'color_scheme';
COLORS        : 'colors';
FILL          : 'fill';
GRADIENT      : 'gradient';
RANDOM_COLORS : 'randomColors';

LBRACK        : '[';
RBRACK        : ']';

ARROW         : '->';

LOGICAL_AND   : '&&';
LOGICAL_OR    : '||';

SHIFT_LEFT    : '<<';
SHIFT_RIGHT   : '>>';

LTE           : '<=';
GTE           : '>=';

EQ            : '==';
NEQ           : '!=';

NOT           : '!';
BIT_AND       : '&';
BIT_XOR       : '^';
BIT_OR        : '|';

PLUS          : '+';
MINUS         : '-';
MUL           : '*';
DIV           : '/';
MOD           : '%';

LT            : '<';
GT            : '>';

ASSIGN        : '=';
DOT           : '.';
COLON         : ':';
COMMA         : ',';
LPAREN        : '(';
RPAREN        : ')';
SEMI          : ';';

ID            : [a-zA-Z_] [a-zA-Z0-9_]*;

INT           : [0-9]+;

COLOR         : '#' HEX HEX HEX HEX HEX HEX;

fragment HEX  : [0-9a-fA-F];

LINE_COMMENT  : '//' ~[\r\n]* -> channel(HIDDEN);

WS            : [ \t\r\n]+ -> skip;