package sleep.parser;

public class CommentRule extends Rule {
    public int getType() {
        return PRESERVE_SINGLE;
    }

    public String toString() {
        return "Comment parsing information";
    }

    public String wrap(String var1) {
        String var2 = '#' +
                var1 +
                '\n';
        return var2;
    }

    public boolean isLeft(char var1) {
        return var1 == '#';
    }

    public boolean isRight(char var1) {
        return var1 == '\n';
    }

    public boolean isMatch(char var1) {
        return false;
    }

    public boolean isBalanced() {
        return true;
    }

    public Rule copyRule() {
        return this;
    }

    public void witnessOpen(Token var1) {
    }

    public void witnessClose(Token var1) {
    }
}
