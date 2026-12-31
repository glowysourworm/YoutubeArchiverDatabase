package YoutubeArchiverDatabase.service;

import YoutubeArchiverDatabase.database.model.ChannelView;
import YoutubeArchiverDatabase.database.model.YoutubeArchiverEntityBase;
import YoutubeArchiverDatabase.model.service.search.SearchFilterModel;
import YoutubeArchiverDatabase.model.shellRunner.YoutubeDownloader.VideoMetadata.YoutubeVideoMetadata;
import YoutubeArchiverDatabase.service.model.EntityResult;

import java.nio.file.Path;
import java.util.List;

public interface IYoutubeArchiverDatabaseConnection
{
    // Service Methods
    EntityResult AddUpdateChannels(List<ChannelView> entities) throws Exception;
    EntityResult ApplyYoutubeMetadata(YoutubeVideoMetadata metadata) throws Exception;
    EntityResult ApplyMediaDownload(String videoId, Path mediaFile, boolean audioOnly) throws Exception;

    // Session Methods
    <T extends YoutubeArchiverEntityBase> EntityResult AddUpdate(Class<T> entityType, T entity) throws Exception;
    <T extends YoutubeArchiverEntityBase> EntityResult AddUpdateBulk(Class<T> entityType, List<T> entities) throws Exception;
    <T extends YoutubeArchiverEntityBase> EntityResult ApplyStoredProcedure(Class<T> entityType, String name) throws Exception;
    EntityResult SelectMany(SearchFilterModel search) throws Exception;
    EntityResult SelectOne(SearchFilterModel search) throws Exception;
    EntityResult Count(SearchFilterModel search) throws Exception;
    <T extends YoutubeArchiverEntityBase> EntityResult Find(Class<T> entityType, Object primaryKey) throws Exception;
}
