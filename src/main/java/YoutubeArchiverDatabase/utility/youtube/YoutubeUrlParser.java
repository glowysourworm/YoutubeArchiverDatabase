package YoutubeArchiverDatabase.utility.youtube;

import java.util.Arrays;

/// Youtube Url Parser:  Currently set up for trailing matches (e.g. http://www.youtube.com/a/b/c/?v={videoId}). The
/// parser will be a work in progress. There may be a decent regex library out there for this already.
public class YoutubeUrlParser
{
    final String[] CHANNEL_URL_FORMATS = {
            "{scheme}://{domain-chunk}/{channelName}",
            "{scheme}://{domain-chunk}/channel/{channelId}",
    };
    final String[] VIDEO_URL_FORMATS = {
            "{scheme}://{domain-chunk}/watch?v={videoId}",
            "{scheme}://{domain-chunk}/watch/{videoId}"
    };
    final String[] URL_SCHEMES = {
            "http",
            "https"
    };
    final String[] URL_DOMAIN_CHUNKS = {
            "www.youtube.com"
    };

    String result;

    public YoutubeUrlParser()
    {
        this.result = null;
    }

    public String GetResult()
    {
        return this.result;
    }
    private void Reset()
    {
        this.result = null;
    }

    public boolean ParseVideoId(String url)
    {
        this.result = Parse(url, VIDEO_URL_FORMATS, "{videoId}");

        return this.result != null;
    }

    public boolean ParseChannelName(String url)
    {
        this.result = Parse(url, CHANNEL_URL_FORMATS, "{channelName}");

        return this.result != null;
    }

    public boolean ParseChannelId(String url)
    {
        this.result = Parse(url, CHANNEL_URL_FORMATS, "{channelId}");

        return this.result != null;
    }

    private String Parse(String url, String[] formats, String matcher)
    {
        if (url == null || url.isBlank())
            throw new IllegalArgumentException("Invalid Url");

        Reset();

        for (var format : formats)
        {
            for (var scheme : URL_SCHEMES)
            {
                for (var domain : URL_DOMAIN_CHUNKS)
                {
                    // Procedure
                    //
                    // 1) Replace the parts to try a match
                    // 2) Check for a match that leaves the template that is desired
                    //
                    var localUrl = format.replace("{scheme}", scheme).replace("{domain-chunk}", domain);

                    // First Mismatch
                    var matchIndex = localUrl.indexOf(matcher);
                    var index = Arrays.mismatch(url.toCharArray(), localUrl.toCharArray());

                    if (index == matchIndex)
                    {
                        return url.replace(localUrl.substring(0, matchIndex), "");
                    }
                }
            }
        }

        return null;
    }
}
