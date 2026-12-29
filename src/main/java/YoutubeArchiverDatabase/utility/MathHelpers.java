package YoutubeArchiverDatabase.utility;

public class MathHelpers
{
    public static double CalculateRunningAverage(double currentAverage, double currentData, int currentCount)
    {
        return currentAverage + ((currentData - currentAverage) / (double)currentCount);
    }
}
