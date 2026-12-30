/**
 * 중위 표기 수식을 후위 표기 Token 리스트로 변환한다.
 * - 공백 유무에 관계없이 토큰화(추가 점수 요구사항 충족)
 * - 괄호 짝 검사((), {}, []), 연산자/피연산자 유효성 검사 수행
 */
public class PostfixConverter {

    public MyArrayList<Token> convert(String input) {
        if (input == null || input.trim().isEmpty()) {
            throw new IllegalArgumentException("수식이 비어 있습니다.");
        }

        MyArrayList<String> rawTokens = tokenize(input);
        MyArrayList<Token> postfix = new MyArrayList<>();
        MyStack<String> opStack = new MyStack<>();

        boolean expectOperand = true;

        for (int i = 0; i < rawTokens.size(); i++) {
            String raw = rawTokens.get(i);

            if (isOpeningBracket(raw)) {
                if (!expectOperand) {
                    throw new IllegalArgumentException("연산자 없이 여는 괄호가 왔습니다: " + raw);
                }
                opStack.push(raw);
                expectOperand = true;
            } else if (isClosingBracket(raw)) {
                if (expectOperand) {
                    throw new IllegalArgumentException("닫는 괄호 앞에 피연산자가 누락되었습니다: " + raw);
                }
                while (!opStack.isEmpty() && !isOpeningBracket(opStack.peek())) {
                    postfix.add(Token.ofOperator(opStack.pop()));
                }
                if (opStack.isEmpty()) {
                    throw new IllegalArgumentException("짝이 맞지 않는 닫는 괄호입니다: " + raw);
                }
                String open = opStack.pop();
                if (!isMatchingBracket(open, raw)) {
                    throw new IllegalArgumentException("괄호 짝이 일치하지 않습니다: " + open + " vs " + raw);
                }
                expectOperand = false;
            } else if (isNumber(raw)) {
                if (!expectOperand) {
                    throw new IllegalArgumentException("연산자 없이 피연산자가 연속되었습니다: " + raw);
                }
                postfix.add(Token.ofNumber(parseInteger(raw)));
                expectOperand = false;
            } else {
                Token currentOp = resolveOperator(raw, expectOperand);
                while (!opStack.isEmpty() && !isOpeningBracket(opStack.peek())) {
                    int topIsp = Token.getOperatorPrecedence(opStack.peek());
                    int curIcp = currentOp.getIncomingPrecedence();
                    boolean shouldPop = currentOp.isLeftAssociative()
                        ? (topIsp <= curIcp)
                        : (topIsp < curIcp);
                    if (!shouldPop) {
                        break;
                    }
                    postfix.add(Token.ofOperator(opStack.pop()));
                }
                opStack.push(currentOp.getOperator());
                expectOperand = true;
            }
        }

        if (expectOperand) {
            throw new IllegalArgumentException("수식이 피연산자 없이 끝났습니다.");
        }

        while (!opStack.isEmpty()) {
            String top = opStack.pop();
            if (isOpeningBracket(top)) {
                throw new IllegalArgumentException("닫히지 않은 괄호가 남아 있습니다: " + top);
            }
            postfix.add(Token.ofOperator(top));
        }
        return postfix;
    }

    private MyArrayList<String> tokenize(String input) {
        MyArrayList<String> tokens = new MyArrayList<>();
        int i = 0;
        int len = input.length();

        while (i < len) {
            char ch = input.charAt(i);
            if (Character.isWhitespace(ch)) {
                i++;
            } else if (Character.isDigit(ch)) {
                int start = i;
                while (i < len && Character.isDigit(input.charAt(i))) {
                    i++;
                }
                tokens.add(input.substring(start, i));
            } else if (ch == '>' && i + 2 < len && input.charAt(i + 1) == '>' && input.charAt(i + 2) == '>') {
                tokens.add(">>>");
                i += 3;
            } else if ((ch == '<' && i + 1 < len && input.charAt(i + 1) == '<')
                || (ch == '>' && i + 1 < len && input.charAt(i + 1) == '>')) {
                tokens.add(input.substring(i, i + 2));
                i += 2;
            } else if (isSingleCharSymbol(ch)) {
                tokens.add(String.valueOf(ch));
                i++;
            } else {
                throw new IllegalArgumentException("유효하지 않은 문자입니다: '" + ch + "'");
            }
        }
        return tokens;
    }

    private Token resolveOperator(String raw, boolean expectOperand) {
        if (expectOperand) {
            if (raw.equals("-")) {
                return Token.ofOperator("m");
            }
            if (raw.equals("~")) {
                return Token.ofOperator("~");
            }
            throw new IllegalArgumentException("이항 연산자가 잘못된 위치에 왔습니다: " + raw);
        }
        if (raw.equals("~")) {
            throw new IllegalArgumentException("단항 연산자 '~' 앞에 이항 연산자가 누락되었습니다.");
        }
        return Token.ofOperator(raw);
    }

    private static boolean isSingleCharSymbol(char ch) {
        return switch (ch) {
            case '+', '-', '*', '/', '%', '~', '&', '|', '^', '(', ')', '{', '}', '[', ']' -> true;
            default -> false;
        };
    }

    private static boolean isOpeningBracket(String s) {
        return switch (s) {
            case "(", "{", "[" -> true;
            default -> false;
        };
    }

    private static boolean isClosingBracket(String s) {
        return switch (s) {
            case ")", "}", "]" -> true;
            default -> false;
        };
    }

    private static boolean isMatchingBracket(String open, String close) {
        return switch (open) {
            case "(" -> close.equals(")");
            case "{" -> close.equals("}");
            case "[" -> close.equals("]");
            default -> false;
        };
    }

    private static boolean isNumber(String s) {
        if (s.isEmpty()) {
            return false;
        }
        for (int i = 0; i < s.length(); i++) {
            if (!Character.isDigit(s.charAt(i))) {
                return false;
            }
        }
        return true;
    }

    private static int parseInteger(String s) {
        try {
            return Integer.parseInt(s);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("int 범위를 초과하는 정수입니다: " + s);
        }
    }
}
