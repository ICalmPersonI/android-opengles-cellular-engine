grammar Expression;

parse
    : expr EOF
    ;

expr
    : ID '(' exprList? ')'                          # CallExpr
    | '(' expr ')'                                  # ParensExpr
    | ('+' | '-' | '!' | '~') expr                  # UnaryExpr
    | expr ('*' | '/' | '%') expr                   # MulDivExpr
    | expr ('+' | '-') expr                         # AddSubExpr
    | expr ('<<' | '>>') expr                       # ShiftExpr
    | expr ('<' | '<=' | '>' | '>=') expr           # RelationalExpr
    | expr ('==' | '!=') expr                       # EqualityExpr
    | expr '&' expr                                 # BitwiseAndExpr
    | expr '^' expr                                 # BitwiseXorExpr
    | expr '|' expr                                 # BitwiseOrExpr
    | expr '&&' expr                                # LogicalAndExpr
    | expr '||' expr                                # LogicalOrExpr
    | INT                                           # IntExpr
    | ID                                            # IdExpr
    ;

exprList
    : expr (',' expr)*
    ;

ID  : [a-zA-Z_][a-zA-Z0-9_]* ;
INT : [0-9]+ ;
WS  : [ \t\r\n]+ -> skip ;