public class Scoring 
{
    private int score;
    private int powers;
    private int tens;
    private int negs;

    public void power()
    {
        score += 15;
        powers++;
    }
    public void ten()
    {
        score += 10;
        tens++;
    }
    public void neg(Boolean other)
    {
        if (!other) {
            score -= 5;
            negs++;
        }
    }
    public int getScore()
    {
        return score;
    }
    public String getPTN()
    {
        return powers + "/" + tens + "/" + negs;
    }
}
