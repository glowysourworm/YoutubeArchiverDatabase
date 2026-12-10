package YoutubeArchiverDatabase.ServiceRunner.ServiceRunnerModel.YoutubeDownloader.LiveChat;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.ArrayList;

public class ReplayChatItemAction
{
    @JsonProperty("actions")
    public ArrayList<Action> getActions()
    {
        return this.actions;
    }

    public void setActions(ArrayList<Action> actions)
    {
        this.actions = actions;
    }

    ArrayList<Action> actions;

    @JsonProperty("videoOffsetTimeMsec")
    public String getVideoOffsetTimeMsec()
    {
        return this.videoOffsetTimeMsec;
    }

    public void setVideoOffsetTimeMsec(String videoOffsetTimeMsec)
    {
        this.videoOffsetTimeMsec = videoOffsetTimeMsec;
    }

    String videoOffsetTimeMsec;
}
