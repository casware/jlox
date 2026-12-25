statement       ->  exprStmt
                    | ifStmt
                    | printStmt
                    | returnStmt
                    | whileStmt
                    | forStmt
                    | block;

forStmt         -> "for" "(" (varDecl | exprStmt | ";")
                    expression? ";"
                    expression? ")" statement ;

returnStmt      -> "return" expression? ";" ;

whileStmt        -> "while" "(" expression ")" statement ;

block           ->  "{" declaration* "}"

ifStmt          ->  "if" "(" expression ")" statement
                    ( "else" statement )? ;

expression      -> assignment ;
assignment      -> (call ".")? IDENTIFIER "=" assignment | logic_or ;
logic_or        -> logic_and ( "or" logic_and )* ;
logic_and       -> comma ( "and" comma )* ;
comma           -> expression "," expression
unary           -> ( "!" | "-" ) unary | call ;
call            -> primary ( "(" arguments? ")" | "." IDENTIFIER )* ;
arguments       -> expression ( "," expression )* ;

declaration     -> funDecl
                    | classDecl
                    | varDecl
                    | statement ;
classDecl       -> "class" IDENTIFIER ("<" IDENTIFIER )? "{" function* "}" ;
/* class Breakfast { cook() { print "yep"; }  serve(who) { print "Enjoy"; } }*/
funDecl         -> "fun" function ;
function        -> IDENTIFIER "(" parameters? ")" block;
parameters      -> IDENTIFIER ( "," IDENTIFIER )* ;
primary         -> "true" | "false" | "nil" | "this" | NUMBER | STRING | IDENTIFIER | "(" expression ")"
                    | "super" "." IDENTIFIER ; 
