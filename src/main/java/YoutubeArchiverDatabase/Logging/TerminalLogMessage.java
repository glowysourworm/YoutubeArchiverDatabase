package YoutubeArchiverDatabase.Logging;

import java.util.Locale;

public class TerminalLogMessage extends LogMessage
{
    // These are application specific sub-types
    public static final String InfoSubType = "[info]";
    public static final String WarningSubType = "[warning]";
    public static final String ErrorSubType = "[error]";
    public static final String DownloadSubType = "[download]";
    public static final String YoutubeDownloader = "yt-dlp";
    public static final String YoutubeSubSystemType = "[youtube]";
    public static final String NodeSubSystemType = "[jsc:node]";


    public String SubType;
    public String SystemType;
    public String SubSystemType;

    public TerminalLogMessage()
    {
        super();

        this.SubType = InfoSubType;
        this.SystemType = YoutubeDownloader;
        this.SubSystemType = null;
    }

    public void ParseTypeInformation()
    {
        // [download]
        if (this.Message.toLowerCase().contains(TerminalLogMessage.DownloadSubType))
        {
            this.SubType = InfoSubType;
            this.Message = this.Message.replace(TerminalLogMessage.DownloadSubType, "");
        }

        // [error]
        else if (this.Message.toLowerCase().contains(TerminalLogMessage.ErrorSubType))
        {
            this.SubType = ErrorSubType;
            this.Message = this.Message.replace(TerminalLogMessage.ErrorSubType, "");
        }

        // [warning]
        else if (this.Message.toLowerCase().contains(TerminalLogMessage.WarningSubType))
        {
            this.SubType = WarningSubType;
            this.Message = this.Message.replace(TerminalLogMessage.WarningSubType, "");
        }

        // [info]
        else if (this.Message.toLowerCase().contains(TerminalLogMessage.InfoSubType))
        {
            this.SubType = InfoSubType;
            this.Message = this.Message.replace(TerminalLogMessage.InfoSubType, "");
        }

        // [youtube]
        if (this.Message.toLowerCase(Locale.ROOT).contains(TerminalLogMessage.YoutubeSubSystemType))
        {
            this.SubSystemType = "youtube";
            this.Message = this.Message.replace(TerminalLogMessage.YoutubeSubSystemType, "");
        }

        // [jsc:node]
        if (this.Message.toLowerCase(Locale.ROOT).contains(TerminalLogMessage.NodeSubSystemType))
        {
            this.SubSystemType = "jsc:node";
            this.Message = this.Message.replace(TerminalLogMessage.NodeSubSystemType, "");
        }
    }

    public boolean GetIsInfo()
    {
        return this.SubType.equals(InfoSubType);
    }
    public boolean GetIsWarning()
    {
        return this.SubType.equals(WarningSubType);
    }
    public boolean GetIsError()
    {
        return this.SubType.equals(ErrorSubType);
    }
    public boolean GetIsDownload()
    {
        return this.SubType.equals(DownloadSubType);
    }
}
