package YoutubeArchiverDatabase.ServiceRunner.ServiceRunnerModel.YoutubeDownloader.VideoMetadata;

import java.util.ArrayList;

public class Format
{
    public String format_id;
    public String format_note;
    public String ext;
    public String protocol;
    public String acodec;
    public String vcodec;
    public String url;
    public int width;
    public int height;
    public double fps;
    public int rows;
    public int columns;
    public ArrayList<Fragment> fragments;
    public String audio_ext;
    public String video_ext;
    public double vbr;
    public double abr;
    public String resolution;
    public double aspect_ratio;
    public String format;
    public int asr;
    public long filesize;
    public int source_preference;
    public int audio_channels;
    public double quality;
    public boolean has_drm;
    public double tbr;
    public long filesize_approx;
    public String language;
    public int language_preference;
    public String container;
    public int available_at;
    //public DownloaderOptions downloader_options;
    public String manifest_url;
    public String dynamic_range;
}
