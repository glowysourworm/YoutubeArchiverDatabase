package YoutubeArchiverDatabase.utility.youtube;

import YoutubeArchiverDatabase.exception.UnhandledTypeException;

import java.util.Arrays;

/// Youtube Url Parser:  Currently set up for trailing matches (e.g. http://www.youtube.com/a/b/c/?v={videoId}). The
/// parser will be a work in progress. There may be a decent regex library out there for this already.
public class YoutubeUrlParser
{
    private static final String COMMENT_URL = "https://www.youtube.com/watch?v=%1s&lc=%2s";
    final String[] CHANNEL_URL_FORMATS = {
            "{scheme}://{domain-chunk}/{channelName}",
            "{scheme}://{domain-chunk}/channel/{channelId}",
    };
    final String[] VIDEO_URL_FORMATS = {
            "{scheme}://{domain-chunk}/watch?v={videoId}",
            "{scheme}://{domain-chunk}/watch/{videoId}"
    };
    final String[] COMMENT_URL_FORMATS = {
            "{scheme}://{domain-chunk}/watch?v={videoId}&c={commentId}",
            "{scheme}://{domain-chunk}/watch?c={commentId}&v={videoId}",
    };
    final String[] URL_SCHEMES = {
            "http",
            "https"
    };
    final String[] URL_DOMAIN_CHUNKS = {
            "www.youtube.com"
    };

    private final YoutubeUrlType urlType;
    String result;

    public YoutubeUrlParser(YoutubeUrlType urlType)
    {
        this.urlType = urlType;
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

    public boolean Parse(String url)
    {
        switch (this.urlType)
        {
            case ChannelName:
            {
                this.result = Parse(url, CHANNEL_URL_FORMATS, "{channelName}");

                return this.result != null;
            }
            case ChannelId:
            {
                this.result = Parse(url, CHANNEL_URL_FORMATS, "{channelId}");

                return this.result != null;
            }
            case Video:
            {
                this.result = Parse(url, VIDEO_URL_FORMATS, "{videoId}");

                return this.result != null;
            }
            case Comment:
            {
                this.result = Parse(url, COMMENT_URL_FORMATS, "{commentId}");

                return this.result != null;
            }
            default:
                throw new UnhandledTypeException("Unhandled youtube url type: " + this.urlType);
        }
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
