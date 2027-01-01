DELETE FROM channelgroupmap;
DELETE FROM chatgroupmap;
DELETE FROM commentgroupmap;
DELETE FROM usergroupmap;
DELETE FROM videogroupmap;
DELETE FROM entitygroup;
DELETE FROM entitygrouptype;

DELETE FROM language;

DELETE FROM searchfilter;
DELETE FROM servicerunnerchannel;
DELETE FROM servicerunnervideo;

DELETE FROM youtubeuserchannelmap;

DELETE FROM youtubechanneloffline;
DELETE FROM youtubechatoffline;
DELETE FROM youtubecommentoffline;
DELETE FROM youtubeuseroffline;
DELETE FROM youtubevideooffline;

DELETE FROM youtubevideoextension;
DELETE FROM youtubecommenthistorical;

DELETE FROM youtubechat;

-- Detach self-references
UPDATE youtubecomment SET parentId = NULL;
DELETE FROM youtubecomment;

DELETE FROM youtubeuser;
DELETE FROM youtubevideo;
DELETE FROM youtubechannel;