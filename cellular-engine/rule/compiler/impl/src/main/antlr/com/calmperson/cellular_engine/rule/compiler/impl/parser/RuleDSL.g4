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
    : bindingStructFieldName LPAREN integer RPAREN SEMI
    ;

bindingStructFieldName
    : bindingName
    ;


// ============================================================
// DEFINITIONS
// ============================================================

definitionsSection
    : DEFINITIONS COLON definition*
    ;

definition
    : bindingDefinitionName COLON definitionBody
    ;

definitionBody
    : expr SEMI
    | caseClause+ defaultClause
    ;

bindingDefinitionName
    : bindingName
    ;


// ============================================================
// STATES
// ============================================================

statesSection
    : STATES COLON stateDefinition*
    ;

stateDefinition
    : bindingStateName COLON stateField+
    ;

stateField
    : stateFieldName ASSIGN stateFieldBody
    ;

stateFieldName
    : identifier
    ;

stateFieldBody
    : expr SEMI
    | caseClause+ defaultClause
    ;

bindingStateName
    : bindingName
    ;


// ============================================================
// OUTPUT
// ============================================================

outputSection
    : OUTPUT COLON outputBody
    ;

outputBody
     : outputCase* defaultOutput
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
    : expr ARROW outputState SEMI
    ;

defaultOutput
    : DEFAULT ARROW outputState SEMI
    ;

outputState
    : identifier
    ;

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
    : LBRACK integer RBRACK
    ;

fillCall
    : FILL LPAREN colorValue RPAREN
    ;

gradientCall
    : GRADIENT LPAREN colorValue (COMMA colorValue)+ RPAREN
    ;

randomColorsCall
    : RANDOM_COLORS LPAREN integer RPAREN
    ;

colorValue
    : COLOR
    ;

// ============================================================
// BINDING_NAME
// ============================================================
bindingName
    : identifier
    ;

// ============================================================
// INTEGER
// ============================================================
integer
    : INT
    ;

// ============================================================
// EXPRESSION
// ============================================================

expr
    : expr DOT memberName                         # MemberAccessExpr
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
// MEMBER_NAME
// ============================================================
memberName
    : identifier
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

COLOR         : '#' HEX HEX HEX HEX HEX HEX HEX HEX;

fragment HEX  : [0-9a-fA-F];

LINE_COMMENT  : '//' ~[\r\n]* -> channel(HIDDEN);

WS            : [ \t\r\n]+ -> skip;