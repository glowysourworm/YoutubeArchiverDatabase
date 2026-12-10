package YoutubeArchiverDatabase.ServiceRunner.ServiceRunnerModel.YoutubeDownloader.LiveChat;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.ArrayList;

public class Message
{
    @JsonProperty("runs")
    public ArrayList<Run> getRuns()
    {
        return this.runs;
    }

    public void setRuns(ArrayList<Run> runs)
    {
        this.runs = runs;
    }

    ArrayList<Run> runs;
}
