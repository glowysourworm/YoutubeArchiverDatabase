-- --------------------------------------------------------
-- Host:                         127.0.0.1
-- Server version:               12.0.2-MariaDB - mariadb.org binary distribution
-- Server OS:                    Win64
-- HeidiSQL Version:             12.11.0.7065
-- --------------------------------------------------------

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET NAMES utf8 */;
/*!50503 SET NAMES utf8mb4 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;


-- Dumping database structure for YoutubeArchiver
DROP DATABASE IF EXISTS `YoutubeArchiver`;
CREATE DATABASE IF NOT EXISTS `youtubearchiver` /*!40100 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_uca1400_ai_ci */;
USE `YoutubeArchiver`;

-- Dumping structure for view YoutubeArchiver.channelview
DROP VIEW IF EXISTS `channelview`;
-- Creating temporary table to overcome VIEW dependency errors
CREATE TABLE `channelview` (
	`id` VARCHAR(1) NOT NULL COLLATE 'utf8mb4_uca1400_ai_ci',
	`unread` BIT(1) NOT NULL,
	`important` BIT(1) NOT NULL,
	`suspicious` BIT(1) NOT NULL,
	`malicious` BIT(1) NOT NULL,
	`dateDeletedOnline` DATETIME NULL,
	`dateCreated` DATETIME NOT NULL,
	`dateModified` DATETIME NOT NULL,
	`dateDeleted` DATETIME NULL,
	`apiCreated` BIT(1) NOT NULL,
	`hashValue` VARCHAR(1) NOT NULL COLLATE 'utf8mb4_uca1400_ai_ci',
	`title` VARCHAR(1) NOT NULL COLLATE 'utf8mb4_uca1400_ai_ci',
	`thumbnailURL` VARCHAR(1) NULL COLLATE 'utf8mb4_uca1400_ai_ci',
	`bannerURL` VARCHAR(1) NULL COLLATE 'utf8mb4_uca1400_ai_ci',
	`description` VARCHAR(1) NULL COLLATE 'utf8mb4_uca1400_ai_ci',
	`followerCount` INT(11) NULL,
	`verified` BIT(1) NULL,
	`subscribed` BIT(1) NULL,
	`owned` BIT(1) NULL
);

-- Dumping structure for view YoutubeArchiver.commenthistoricalview
DROP VIEW IF EXISTS `commenthistoricalview`;
-- Creating temporary table to overcome VIEW dependency errors
CREATE TABLE `commenthistoricalview` (
	`id` VARCHAR(1) NOT NULL COLLATE 'utf8mb4_uca1400_ai_ci',
	`commentId` VARCHAR(1) NOT NULL COLLATE 'utf8mb4_uca1400_ai_ci',
	`text` VARCHAR(1) NULL COLLATE 'utf8mb4_uca1400_ai_ci',
	`dateCreated` DATETIME NOT NULL,
	`dateModified` DATETIME NOT NULL,
	`dateDeleted` DATETIME NULL,
	`apiCreated` BIT(1) NOT NULL,
	`hashValue` VARCHAR(1) NOT NULL COLLATE 'utf8mb4_uca1400_ai_ci'
);

-- Dumping structure for view YoutubeArchiver.commentview
DROP VIEW IF EXISTS `commentview`;
-- Creating temporary table to overcome VIEW dependency errors
CREATE TABLE `commentview` (
	`id` VARCHAR(1) NOT NULL COLLATE 'utf8mb4_uca1400_ai_ci',
	`parentId` VARCHAR(1) NULL COLLATE 'utf8mb4_uca1400_ai_ci',
	`userId` VARCHAR(1) NOT NULL COLLATE 'utf8mb4_uca1400_ai_ci',
	`channelId` VARCHAR(1) NOT NULL COLLATE 'utf8mb4_uca1400_ai_ci',
	`videoId` VARCHAR(1) NOT NULL COLLATE 'utf8mb4_uca1400_ai_ci',
	`text` VARCHAR(1) NULL COLLATE 'utf8mb4_uca1400_ai_ci',
	`unread` BIT(1) NOT NULL,
	`important` BIT(1) NOT NULL,
	`suspicious` BIT(1) NOT NULL,
	`malicious` BIT(1) NOT NULL,
	`dateDeletedOnline` DATETIME NULL,
	`dateCreated` DATETIME NOT NULL,
	`dateModified` DATETIME NOT NULL,
	`dateDeleted` DATETIME NULL,
	`apiCreated` BIT(1) NOT NULL,
	`hashValue` VARCHAR(1) NOT NULL COLLATE 'utf8mb4_uca1400_ai_ci'
);

-- Dumping structure for procedure YoutubeArchiver.DeleteChannel
DROP PROCEDURE IF EXISTS `DeleteChannel`;
DELIMITER //
CREATE PROCEDURE `DeleteChannel`(
	IN `ChannelId` VARCHAR(50)
)
    COMMENT 'Soft deletes channel entities'
BEGIN

-- Channel
UPDATE trackedentity t SET deletedDate = NOW() WHERE t.id = ChannelId;

-- Temp Table (drop)
DROP TEMPORARY TABLE IF EXISTS channel_videos;
DROP TEMPORARY TABLE IF EXISTS channel_comments;
DROP TEMPORARY TABLE IF EXISTS channel_chat;

-- Temp Table
CREATE TEMPORARY TABLE channel_videos AS SELECT * FROM youtubevideo v WHERE v.channelId = ChannelId;
CREATE TEMPORARY TABLE channel_comments AS SELECT * FROM youtubecomment c WHERE c.channelId = ChannelId;
CREATE TEMPORARY TABLE channel_chat AS SELECT c.* FROM youtubechat c JOIN channel_videos v ON c.videoId = v.onlineEntityId;

-- Video Related
UPDATE trackedEntity t JOIN youtubecomment c ON c.onlineEntityId = t.id JOIN channel_videos v ON v.onlineEntityId = c.videoId SET t.deletedDate = NOW();
UPDATE trackedEntity t JOIN youtubechat c ON c.onlineEntityId = t.id JOIN channel_videos v ON v.onlineEntityId = c.videoId SET t.deletedDate = NOW();
UPDATE trackedentity t JOIN localcomment c ON c.trackedEntityId = t.id JOIN channel_videos v ON v.onlineEntityId = c.attachedTrackedEntityId SET t.deletedDate = NOW();
UPDATE trackedentity t JOIN servicerunner s ON s.trackedEntityId = t.id JOIN channel_videos v ON v.onlineEntityId = s.targetId SET t.deletedDate = NOW();

-- Comment Related (comment history, local comment (live chat), local comment (another comment))
UPDATE trackedentity t JOIN youtubecommenthistorical h ON h.trackedEntityId = t.id JOIN channel_comments c ON h.commentId = c.onlineEntityId SET t.deletedDate = NOW();
UPDATE trackedentity t JOIN localcomment c ON c.trackedEntityId = t.id JOIN channel_chat cc ON c.attachedTrackedEntityId = cc.onlineEntityId SET t.deletedDate = NOW();
UPDATE trackedentity t JOIN localcomment c ON c.trackedEntityId = t.id JOIN channel_comments cc ON c.attachedTrackedEntityId = cc.onlineEntityId SET t.deletedDate = NOW();

-- Clean up before exiting
DROP TEMPORARY TABLE IF EXISTS channel_videos;
DROP TEMPORARY TABLE IF EXISTS channel_comments;
DROP TEMPORARY TABLE IF EXISTS channel_chat;

END//
DELIMITER ;

-- Dumping structure for procedure YoutubeArchiver.DeleteVideo
DROP PROCEDURE IF EXISTS `DeleteVideo`;
DELIMITER //
CREATE PROCEDURE `DeleteVideo`(
	IN `VideoId` VARCHAR(50)
)
    COMMENT 'Soft deletes entity tree for YoutubeVideo'
BEGIN

UPDATE trackedentity t SET deletedDate = NOW() WHERE t.id = VideoId;
UPDATE trackedEntity t JOIN youtubecomment c ON c.onlineEntityId = t.id SET t.deletedDate = NOW() WHERE c.videoId = VideoId;
UPDATE trackedEntity t JOIN youtubechat c ON c.onlineEntityId = t.id SET t.deletedDate = NOW() WHERE c.videoId = VideoId;
UPDATE trackedentity t JOIN localcomment c ON c.trackedEntityId = t.id SET t.deletedDate = NOW() WHERE c.attachedTrackedEntityId = VideoId;
UPDATE trackedentity t JOIN servicerunner s ON s.trackedEntityId = t.id SET t.deletedDate = NOW() WHERE s.targetId = VideoId;

END//
DELIMITER ;

-- Dumping structure for table YoutubeArchiver.language
DROP TABLE IF EXISTS `language`;
CREATE TABLE IF NOT EXISTS `language` (
  `family` varchar(100) NOT NULL,
  `name` varchar(100) NOT NULL,
  `iso639_1` varchar(100) NOT NULL,
  `iso639_2` varchar(30) NOT NULL,
  `iso639_2B` varchar(30) DEFAULT NULL,
  PRIMARY KEY (`name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_uca1400_ai_ci COMMENT='ISO 639-1, ISO 639-2, ISO 639-2/B';

-- Data exporting was unselected.

-- Dumping structure for view YoutubeArchiver.livechatview
DROP VIEW IF EXISTS `livechatview`;
-- Creating temporary table to overcome VIEW dependency errors
CREATE TABLE `livechatview` (
	`id` VARCHAR(1) NOT NULL COLLATE 'utf8mb4_uca1400_ai_ci',
	`videoId` VARCHAR(1) NOT NULL COLLATE 'utf8mb4_uca1400_ai_ci',
	`userChannelId` VARCHAR(1) NULL COLLATE 'utf8mb4_uca1400_ai_ci',
	`userSimpleName` VARCHAR(1) NOT NULL COLLATE 'utf8mb4_uca1400_ai_ci',
	`userImageUrl` VARCHAR(1) NULL COLLATE 'utf8mb4_uca1400_ai_ci',
	`postedTimestamp` TIMESTAMP NULL,
	`videoTimestamp` TIMESTAMP NULL,
	`message` VARCHAR(1) NOT NULL COLLATE 'utf8mb4_uca1400_ai_ci',
	`dateDeletedOnline` DATETIME NULL,
	`unread` BIT(1) NOT NULL,
	`important` BIT(1) NOT NULL,
	`suspicious` BIT(1) NOT NULL,
	`malicious` BIT(1) NOT NULL,
	`dateCreated` DATETIME NOT NULL,
	`dateModified` DATETIME NOT NULL,
	`dateDeleted` DATETIME NULL,
	`apiCreated` BIT(1) NOT NULL,
	`hashValue` VARCHAR(1) NOT NULL COLLATE 'utf8mb4_uca1400_ai_ci'
);

-- Dumping structure for table YoutubeArchiver.localcomment
DROP TABLE IF EXISTS `localcomment`;
CREATE TABLE IF NOT EXISTS `localcomment` (
  `trackedEntityId` varchar(100) NOT NULL,
  `attachedTrackedEntityId` varchar(100) NOT NULL DEFAULT '',
  `important` bit(1) NOT NULL,
  `text` varchar(10000) DEFAULT NULL,
  PRIMARY KEY (`trackedEntityId`),
  KEY `LocalCommentAttached_TrackedEntity_FK` (`attachedTrackedEntityId`),
  CONSTRAINT `LocalCommentAttached_TrackedEntity_FK` FOREIGN KEY (`attachedTrackedEntityId`) REFERENCES `trackedentity` (`id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `LocalComment_TrackedEntity_FK` FOREIGN KEY (`trackedEntityId`) REFERENCES `trackedentity` (`id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_uca1400_ai_ci COMMENT='Comment that relates to any of the associated youtube entities; and allows offline data to be stored for reference.';

-- Data exporting was unselected.

-- Dumping structure for view YoutubeArchiver.localcommentview
DROP VIEW IF EXISTS `localcommentview`;
-- Creating temporary table to overcome VIEW dependency errors
CREATE TABLE `localcommentview` (
	`id` VARCHAR(1) NOT NULL COLLATE 'utf8mb4_uca1400_ai_ci',
	`attachedTrackedEntityId` VARCHAR(1) NOT NULL COLLATE 'utf8mb4_uca1400_ai_ci',
	`important` BIT(1) NOT NULL,
	`text` VARCHAR(1) NULL COLLATE 'utf8mb4_uca1400_ai_ci',
	`dateCreated` DATETIME NOT NULL,
	`dateModified` DATETIME NOT NULL,
	`dateDeleted` DATETIME NULL,
	`apiCreated` BIT(1) NOT NULL,
	`hashValue` VARCHAR(1) NOT NULL COLLATE 'utf8mb4_uca1400_ai_ci'
);

-- Dumping structure for table YoutubeArchiver.onlineentity
DROP TABLE IF EXISTS `onlineentity`;
CREATE TABLE IF NOT EXISTS `onlineentity` (
  `trackedEntityId` varchar(100) NOT NULL,
  `unread` bit(1) NOT NULL,
  `dateDeletedOnline` datetime DEFAULT NULL,
  `important` bit(1) NOT NULL,
  `suspicious` bit(1) NOT NULL,
  `malicious` bit(1) NOT NULL,
  PRIMARY KEY (`trackedEntityId`),
  CONSTRAINT `OnlineEntity_TrackedEntity_FK` FOREIGN KEY (`trackedEntityId`) REFERENCES `trackedentity` (`id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_uca1400_ai_ci COMMENT='Tracked Entity that is remote data';

-- Data exporting was unselected.

-- Dumping structure for table YoutubeArchiver.searchfilter
DROP TABLE IF EXISTS `searchfilter`;
CREATE TABLE IF NOT EXISTS `searchfilter` (
  `id` varchar(100) NOT NULL,
  `name` varchar(50) NOT NULL,
  `filterJson` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL CHECK (json_valid(`filterJson`)),
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_uca1400_ai_ci;

-- Data exporting was unselected.

-- Dumping structure for table YoutubeArchiver.servicerunner
DROP TABLE IF EXISTS `servicerunner`;
CREATE TABLE IF NOT EXISTS `servicerunner` (
  `trackedEntityId` varchar(100) NOT NULL,
  `serviceRunnerTypeId` varchar(100) NOT NULL DEFAULT '',
  `targetId` varchar(100) NOT NULL COMMENT 'ID of the OnlineEntity target',
  `attemptFrequencySeconds` int(11) NOT NULL,
  `averageTimeSeconds` double NOT NULL,
  `attemptCount` int(11) NOT NULL,
  `attemptRetryCount` int(11) NOT NULL,
  `attemptMaxRetries` int(11) NOT NULL,
  `includeComments` bit(1) NOT NULL,
  `includeDescription` bit(1) NOT NULL,
  `includeLiveChat` bit(1) NOT NULL,
  `includeFormats` bit(1) NOT NULL,
  `includeSubtitles` bit(1) NOT NULL,
  `includeMediaFile` bit(1) NOT NULL,
  `audioOnly` bit(1) NOT NULL,
  `embedSubtitles` bit(1) NOT NULL,
  `videoFormatId` varchar(20) NOT NULL DEFAULT '',
  `subtitleLanguage` varchar(20) NOT NULL,
  `subtitleFormat` varchar(20) NOT NULL,
  PRIMARY KEY (`trackedEntityId`),
  KEY `ServiceRunner_Type_FK` (`serviceRunnerTypeId`),
  KEY `ServiceRunner_OnlineEntity_FK` (`targetId`),
  CONSTRAINT `ServiceRunner_OnlineEntity_FK` FOREIGN KEY (`targetId`) REFERENCES `onlineentity` (`trackedEntityId`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `ServiceRunner_TrackedEntity_FK` FOREIGN KEY (`trackedEntityId`) REFERENCES `trackedentity` (`id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `ServiceRunner_Type_FK` FOREIGN KEY (`serviceRunnerTypeId`) REFERENCES `servicerunnertype` (`id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_uca1400_ai_ci COMMENT='Table for running a service for (some) online entities (videos, video related entities via yt-dlp, and channels). Some of these are mutually exclusive!';

-- Data exporting was unselected.

-- Dumping structure for table YoutubeArchiver.servicerunnerlog
DROP TABLE IF EXISTS `servicerunnerlog`;
CREATE TABLE IF NOT EXISTS `servicerunnerlog` (
  `id` varchar(100) NOT NULL,
  `serviceRunnerId` varchar(100) NOT NULL,
  `serviceRunTime` timestamp NOT NULL,
  `serviceCompletedTime` timestamp NOT NULL,
  `result` bit(1) NOT NULL DEFAULT b'0',
  `resultMessage` varchar(1000) NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `ServiceRunnerLog_ServiceRunner_FK` (`serviceRunnerId`),
  CONSTRAINT `ServiceRunnerLog_ServiceRunner_FK` FOREIGN KEY (`serviceRunnerId`) REFERENCES `servicerunner` (`trackedEntityId`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_uca1400_ai_ci COMMENT='Clearable log of service runner attempts with details. This would be pruned regularly by the user; or a scheduled regular configuration.';

-- Data exporting was unselected.

-- Dumping structure for table YoutubeArchiver.servicerunnertype
DROP TABLE IF EXISTS `servicerunnertype`;
CREATE TABLE IF NOT EXISTS `servicerunnertype` (
  `id` varchar(100) NOT NULL DEFAULT '',
  `name` varchar(100) NOT NULL DEFAULT '',
  `description` varchar(3000) NOT NULL DEFAULT '',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_uca1400_ai_ci COMMENT='Type enumeration of the service runner(s), with descriptive data.';

-- Data exporting was unselected.

-- Dumping structure for table YoutubeArchiver.trackedentity
DROP TABLE IF EXISTS `trackedentity`;
CREATE TABLE IF NOT EXISTS `trackedentity` (
  `id` varchar(100) NOT NULL,
  `dateCreated` datetime NOT NULL,
  `dateModified` datetime NOT NULL,
  `dateDeleted` datetime DEFAULT NULL,
  `apiCreated` bit(1) NOT NULL,
  `hashValue` varchar(1000) NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_uca1400_ai_ci COMMENT='Base entity for tracking changes to derived entity (tables)';

-- Data exporting was unselected.

-- Dumping structure for table YoutubeArchiver.usergroup
DROP TABLE IF EXISTS `usergroup`;
CREATE TABLE IF NOT EXISTS `usergroup` (
  `trackedEntityId` varchar(100) NOT NULL,
  `name` varchar(100) NOT NULL,
  `description` varchar(1000) DEFAULT NULL,
  PRIMARY KEY (`trackedEntityId`),
  CONSTRAINT `UserGroup_TrackedEntity_FK` FOREIGN KEY (`trackedEntityId`) REFERENCES `trackedentity` (`id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_uca1400_ai_ci COMMENT='Local collection of users associated with a video or channel.';

-- Data exporting was unselected.

-- Dumping structure for table YoutubeArchiver.usergroupusermap
DROP TABLE IF EXISTS `usergroupusermap`;
CREATE TABLE IF NOT EXISTS `usergroupusermap` (
  `id` varchar(100) NOT NULL,
  `userId` varchar(100) NOT NULL,
  `userGroupId` varchar(100) NOT NULL DEFAULT '',
  PRIMARY KEY (`id`),
  KEY `MAP_User_FK` (`userId`),
  KEY `MAP_UserGroup_FK` (`userGroupId`),
  CONSTRAINT `MAP_UserGroup_FK` FOREIGN KEY (`userGroupId`) REFERENCES `usergroup` (`trackedEntityId`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `MAP_User_FK` FOREIGN KEY (`userId`) REFERENCES `youtubeuser` (`onlineEntityId`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_uca1400_ai_ci COMMENT='Maps users to user groups (many to many)';

-- Data exporting was unselected.

-- Dumping structure for view YoutubeArchiver.usergroupview
DROP VIEW IF EXISTS `usergroupview`;
-- Creating temporary table to overcome VIEW dependency errors
CREATE TABLE `usergroupview` (
	`id` VARCHAR(1) NOT NULL COLLATE 'utf8mb4_uca1400_ai_ci',
	`name` VARCHAR(1) NOT NULL COLLATE 'utf8mb4_uca1400_ai_ci',
	`description` VARCHAR(1) NULL COLLATE 'utf8mb4_uca1400_ai_ci',
	`dateCreated` DATETIME NOT NULL,
	`dateModified` DATETIME NOT NULL,
	`dateDeleted` DATETIME NULL,
	`apiCreated` BIT(1) NOT NULL,
	`hashValue` VARCHAR(1) NOT NULL COLLATE 'utf8mb4_uca1400_ai_ci'
);

-- Dumping structure for view YoutubeArchiver.userview
DROP VIEW IF EXISTS `userview`;
-- Creating temporary table to overcome VIEW dependency errors
CREATE TABLE `userview` (
	`id` VARCHAR(1) NOT NULL COLLATE 'utf8mb4_uca1400_ai_ci',
	`name` VARCHAR(1) NOT NULL COLLATE 'utf8mb4_uca1400_ai_ci',
	`userIconURL` VARCHAR(1) NULL COLLATE 'utf8mb4_uca1400_ai_ci',
	`verified` BIT(1) NOT NULL,
	`owned` BIT(1) NULL,
	`dateDeletedOnline` DATETIME NULL,
	`unread` BIT(1) NOT NULL,
	`important` BIT(1) NOT NULL,
	`suspicious` BIT(1) NOT NULL,
	`malicious` BIT(1) NOT NULL,
	`dateCreated` DATETIME NOT NULL,
	`dateModified` DATETIME NOT NULL,
	`dateDeleted` DATETIME NULL,
	`apiCreated` BIT(1) NOT NULL,
	`hashValue` VARCHAR(1) NOT NULL COLLATE 'utf8mb4_uca1400_ai_ci'
);

-- Dumping structure for view YoutubeArchiver.videoview
DROP VIEW IF EXISTS `videoview`;
-- Creating temporary table to overcome VIEW dependency errors
CREATE TABLE `videoview` (
	`id` VARCHAR(1) NOT NULL COLLATE 'utf8mb4_uca1400_ai_ci',
	`unread` BIT(1) NOT NULL,
	`important` BIT(1) NOT NULL,
	`suspicious` BIT(1) NOT NULL,
	`malicious` BIT(1) NOT NULL,
	`dateCreated` DATETIME NOT NULL,
	`dateModified` DATETIME NOT NULL,
	`dateDeleted` DATETIME NULL,
	`apiCreated` BIT(1) NOT NULL,
	`hashValue` VARCHAR(1) NOT NULL COLLATE 'utf8mb4_uca1400_ai_ci',
	`channelId` VARCHAR(1) NOT NULL COLLATE 'utf8mb4_uca1400_ai_ci',
	`title` VARCHAR(1) NULL COLLATE 'utf8mb4_uca1400_ai_ci',
	`imageURL` VARCHAR(1) NULL COLLATE 'utf8mb4_uca1400_ai_ci',
	`categories` VARCHAR(1) NULL COLLATE 'utf8mb4_uca1400_ai_ci',
	`commentCount` INT(11) NULL,
	`descriptionFileName` VARCHAR(1) NULL COLLATE 'utf8mb4_uca1400_ai_ci',
	`duration` TIME NULL,
	`formatId` VARCHAR(1) NULL COLLATE 'utf8mb4_uca1400_ai_ci',
	`formatName` VARCHAR(1) NULL COLLATE 'utf8mb4_uca1400_ai_ci',
	`formatExtension` VARCHAR(1) NULL COLLATE 'utf8mb4_uca1400_ai_ci',
	`formatsFileName` VARCHAR(1) NULL COLLATE 'utf8mb4_uca1400_ai_ci',
	`fullTitle` VARCHAR(1) NULL COLLATE 'utf8mb4_uca1400_ai_ci',
	`isAudioOnlyDownload` BIT(1) NULL,
	`isDownloaded` BIT(1) NULL,
	`isLive` BIT(1) NULL,
	`likeCount` INT(11) NULL,
	`liveStatus` VARCHAR(1) NULL COLLATE 'utf8mb4_uca1400_ai_ci',
	`mediaFileName` VARCHAR(1) NULL COLLATE 'utf8mb4_uca1400_ai_ci',
	`subtitlesFileName` VARCHAR(1) NULL COLLATE 'utf8mb4_uca1400_ai_ci',
	`tags` VARCHAR(1) NULL COLLATE 'utf8mb4_uca1400_ai_ci',
	`viewCount` INT(11) NULL,
	`wasLive` BIT(1) NULL,
	`subscribed` BIT(1) NULL,
	`owned` BIT(1) NULL
);

-- Dumping structure for view YoutubeArchiver.youtubearchiverdiskspace
DROP VIEW IF EXISTS `youtubearchiverdiskspace`;
-- Creating temporary table to overcome VIEW dependency errors
CREATE TABLE `youtubearchiverdiskspace` (
	`Table` VARCHAR(1) NOT NULL COLLATE 'utf8mb3_general_ci',
	`TotalMB` DOUBLE NULL
);

-- Dumping structure for table YoutubeArchiver.youtubechannel
DROP TABLE IF EXISTS `youtubechannel`;
CREATE TABLE IF NOT EXISTS `youtubechannel` (
  `onlineEntityId` varchar(100) NOT NULL,
  `title` varchar(500) NOT NULL,
  `thumbnailURL` varchar(3000) DEFAULT NULL,
  `bannerURL` varchar(3000) DEFAULT NULL,
  `description` varchar(6000) DEFAULT NULL,
  `followerCount` int(11) DEFAULT NULL,
  `verified` bit(1) DEFAULT NULL,
  `subscribed` bit(1) DEFAULT NULL,
  `owned` bit(1) DEFAULT NULL,
  PRIMARY KEY (`onlineEntityId`),
  CONSTRAINT `YoutubeChannel_OnlineEntity_FK` FOREIGN KEY (`onlineEntityId`) REFERENCES `onlineentity` (`trackedEntityId`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_uca1400_ai_ci;

-- Data exporting was unselected.

-- Dumping structure for table YoutubeArchiver.youtubechat
DROP TABLE IF EXISTS `youtubechat`;
CREATE TABLE IF NOT EXISTS `youtubechat` (
  `onlineEntityId` varchar(100) NOT NULL,
  `videoId` varchar(100) NOT NULL,
  `userChannelId` varchar(100) DEFAULT NULL,
  `userSimpleName` varchar(100) NOT NULL,
  `userImageUrl` varchar(3000) DEFAULT NULL,
  `postedTimestamp` timestamp NULL DEFAULT NULL,
  `videoTimestamp` timestamp NULL DEFAULT NULL,
  `message` varchar(300) NOT NULL,
  PRIMARY KEY (`onlineEntityId`),
  KEY `YoutubeChat_YoutubeVideo_FK` (`videoId`),
  CONSTRAINT `YoutubeChat_OnlineEntity_FK` FOREIGN KEY (`onlineEntityId`) REFERENCES `onlineentity` (`trackedEntityId`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `YoutubeChat_YoutubeVideo_FK` FOREIGN KEY (`videoId`) REFERENCES `youtubevideo` (`onlineEntityId`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_uca1400_ai_ci COMMENT='Chat message from a live chat session';

-- Data exporting was unselected.

-- Dumping structure for table YoutubeArchiver.youtubecomment
DROP TABLE IF EXISTS `youtubecomment`;
CREATE TABLE IF NOT EXISTS `youtubecomment` (
  `onlineEntityId` varchar(100) NOT NULL DEFAULT '',
  `parentId` varchar(100) DEFAULT NULL,
  `userId` varchar(100) NOT NULL,
  `channelId` varchar(100) NOT NULL,
  `videoId` varchar(100) NOT NULL DEFAULT '',
  `text` varchar(10000) DEFAULT NULL,
  PRIMARY KEY (`onlineEntityId`),
  KEY `YoutubeComment_YoutubeComment_FK` (`parentId`),
  KEY `YoutubeComment_YoutubeUser_FK` (`userId`),
  KEY `YoutubeComment_YoutubeChannel_FK` (`channelId`),
  KEY `YoutubeComment_YoutubeVideo_FK` (`videoId`),
  CONSTRAINT `YoutubeComment_OnlineEntity_FK` FOREIGN KEY (`onlineEntityId`) REFERENCES `onlineentity` (`trackedEntityId`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `YoutubeComment_YoutubeChannel_FK` FOREIGN KEY (`channelId`) REFERENCES `youtubechannel` (`onlineEntityId`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `YoutubeComment_YoutubeComment_FK` FOREIGN KEY (`parentId`) REFERENCES `youtubecomment` (`onlineEntityId`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `YoutubeComment_YoutubeUser_FK` FOREIGN KEY (`userId`) REFERENCES `youtubeuser` (`onlineEntityId`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `YoutubeComment_YoutubeVideo_FK` FOREIGN KEY (`videoId`) REFERENCES `youtubevideo` (`onlineEntityId`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_uca1400_ai_ci COMMENT='This table is a combination of youtube comment / comment thread fields; and data to be used locally. The youtube ETag field is a youtube fingerprint that also shows if the comment was modified. The rest of the foreign key relationships are for local tables. API created comments imply that the associated user was parsed out of the comment data from the browser; and the created date corresponds to the date that the comment was parsed.';

-- Data exporting was unselected.

-- Dumping structure for table YoutubeArchiver.youtubecommenthistorical
DROP TABLE IF EXISTS `youtubecommenthistorical`;
CREATE TABLE IF NOT EXISTS `youtubecommenthistorical` (
  `trackedEntityId` varchar(100) NOT NULL DEFAULT '',
  `commentId` varchar(100) NOT NULL,
  `text` varchar(10000) DEFAULT NULL,
  PRIMARY KEY (`trackedEntityId`),
  KEY `YoutubeCommentHistorical_YoutubeComment_FK` (`commentId`),
  CONSTRAINT `YoutubeCommentHistorical_TrackedEntity_FK` FOREIGN KEY (`trackedEntityId`) REFERENCES `trackedentity` (`id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `YoutubeCommentHistorical_YoutubeComment_FK` FOREIGN KEY (`commentId`) REFERENCES `youtubecomment` (`onlineEntityId`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_uca1400_ai_ci;

-- Data exporting was unselected.

-- Dumping structure for table YoutubeArchiver.youtubeuser
DROP TABLE IF EXISTS `youtubeuser`;
CREATE TABLE IF NOT EXISTS `youtubeuser` (
  `onlineEntityId` varchar(100) NOT NULL,
  `name` varchar(100) NOT NULL,
  `userIconURL` varchar(3000) DEFAULT NULL,
  `verified` bit(1) NOT NULL,
  PRIMARY KEY (`onlineEntityId`),
  CONSTRAINT `YoutubeUser_OnlineEntity_FK` FOREIGN KEY (`onlineEntityId`) REFERENCES `onlineentity` (`trackedEntityId`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_uca1400_ai_ci COMMENT='This is a local collection of user data based on return values from the youtube google api.';

-- Data exporting was unselected.

-- Dumping structure for table YoutubeArchiver.youtubeuserchannelmap
DROP TABLE IF EXISTS `youtubeuserchannelmap`;
CREATE TABLE IF NOT EXISTS `youtubeuserchannelmap` (
  `id` varchar(100) NOT NULL,
  `userId` varchar(100) NOT NULL,
  `channelId` varchar(100) NOT NULL,
  PRIMARY KEY (`id`),
  KEY `MAP_YoutubeUser_FK` (`userId`),
  KEY `MAP_YoutubeChannel_FK` (`channelId`),
  CONSTRAINT `MAP_YoutubeChannel_FK` FOREIGN KEY (`channelId`) REFERENCES `youtubechannel` (`onlineEntityId`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `MAP_YoutubeUser_FK` FOREIGN KEY (`userId`) REFERENCES `youtubeuser` (`onlineEntityId`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_uca1400_ai_ci;

-- Data exporting was unselected.

-- Dumping structure for table YoutubeArchiver.youtubevideo
DROP TABLE IF EXISTS `youtubevideo`;
CREATE TABLE IF NOT EXISTS `youtubevideo` (
  `onlineEntityId` varchar(100) NOT NULL,
  `channelId` varchar(100) NOT NULL,
  `title` varchar(100) DEFAULT NULL,
  `imageURL` varchar(3000) DEFAULT NULL,
  PRIMARY KEY (`onlineEntityId`),
  KEY `YoutubeVideo_YoutubeChannel_FK` (`channelId`),
  CONSTRAINT `YoutubeVideo_OnlineEntity_FK` FOREIGN KEY (`onlineEntityId`) REFERENCES `onlineentity` (`trackedEntityId`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `YoutubeVideo_YoutubeChannel_FK` FOREIGN KEY (`channelId`) REFERENCES `youtubechannel` (`onlineEntityId`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_uca1400_ai_ci;

-- Data exporting was unselected.

-- Dumping structure for table YoutubeArchiver.youtubevideoextension
DROP TABLE IF EXISTS `youtubevideoextension`;
CREATE TABLE IF NOT EXISTS `youtubevideoextension` (
  `videoId` varchar(100) NOT NULL,
  `fullTitle` varchar(300) DEFAULT NULL,
  `duration` time DEFAULT NULL,
  `viewCount` int(11) DEFAULT NULL,
  `likeCount` int(11) DEFAULT NULL,
  `commentCount` int(11) DEFAULT NULL,
  `isLive` bit(1) DEFAULT NULL,
  `wasLive` bit(1) DEFAULT NULL,
  `isDownloaded` bit(1) DEFAULT NULL,
  `isAudioOnlyDownload` bit(1) DEFAULT NULL,
  `categories` varchar(1000) DEFAULT NULL,
  `tags` varchar(1000) DEFAULT NULL,
  `liveStatus` varchar(50) DEFAULT NULL,
  `formatId` varchar(20) DEFAULT NULL,
  `formatName` varchar(100) DEFAULT NULL,
  `formatExtension` varchar(20) DEFAULT NULL,
  `mediaFileName` varchar(300) DEFAULT NULL,
  `descriptionFileName` varchar(300) DEFAULT NULL,
  `formatsFileName` varchar(300) DEFAULT NULL,
  `subtitlesFileName` varchar(300) DEFAULT NULL,
  PRIMARY KEY (`videoId`),
  CONSTRAINT `YoutubeVideoExtension_YoutubeVideo_FK` FOREIGN KEY (`videoId`) REFERENCES `youtubevideo` (`onlineEntityId`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_uca1400_ai_ci COMMENT='Extended properties for youtube video entities';

-- Data exporting was unselected.

-- Removing temporary table and create final VIEW structure
DROP TABLE IF EXISTS `channelview`;
CREATE ALGORITHM=UNDEFINED SQL SECURITY DEFINER VIEW `channelview` AS SELECT online.trackedEntityId id, online.unread, online.important, online.suspicious, online.malicious, online.dateDeletedOnline,
		 entity.dateCreated, entity.dateModified, entity.dateDeleted, entity.apiCreated, entity.hashValue,
		 yc.title, yc.thumbnailURL, yc.bannerURL, yc.`description`, yc.followerCount, yc.verified, yc.subscribed, yc.owned
		 
FROM youtubechannel yc 
JOIN onlineentity online ON yc.onlineEntityId = online.trackedEntityId 
JOIN trackedentity entity ON online.trackedEntityId = entity.id 
;

-- Removing temporary table and create final VIEW structure
DROP TABLE IF EXISTS `commenthistoricalview`;
CREATE ALGORITHM=UNDEFINED SQL SECURITY DEFINER VIEW `commenthistoricalview` AS SELECT t.trackedEntityId id, t.commentId, t.`text`,
	    entity.dateCreated, entity.dateModified, entity.dateDeleted, entity.apiCreated, entity.hashValue
FROM youtubecommenthistorical t
JOIN trackedentity entity ON t.trackedEntityId = entity.id 
;

-- Removing temporary table and create final VIEW structure
DROP TABLE IF EXISTS `commentview`;
CREATE ALGORITHM=UNDEFINED SQL SECURITY DEFINER VIEW `commentview` AS SELECT c.onlineEntityId id, c.parentId, c.userId, c.channelId, c.videoId, c.`text`,
	    online.unread, online.important, online.suspicious, online.malicious, online.dateDeletedOnline,
	    tracked.dateCreated, tracked.dateModified, tracked.dateDeleted, tracked.apiCreated, tracked.hashValue
FROM youtubecomment c 
JOIN onlineentity online ON online.trackedEntityId = c.onlineEntityId
JOIN trackedentity tracked ON tracked.id = c.onlineEntityId 
;

-- Removing temporary table and create final VIEW structure
DROP TABLE IF EXISTS `livechatview`;
CREATE ALGORITHM=UNDEFINED SQL SECURITY DEFINER VIEW `livechatview` AS SELECT t.onlineEntityId id, t.videoId, t.userChannelId, t.userSimpleName, t.userImageUrl, t.postedTimestamp, t.videoTimestamp, t.message,
	    online.dateDeletedOnline, online.unread, online.important, online.suspicious, online.malicious,
	    entity.dateCreated, entity.dateModified, entity.dateDeleted, entity.apiCreated, entity.hashValue
FROM youtubechat t
JOIN onlineentity online ON t.onlineEntityId = online.trackedEntityId
JOIN trackedentity entity ON t.onlineEntityId = entity.id 
;

-- Removing temporary table and create final VIEW structure
DROP TABLE IF EXISTS `localcommentview`;
CREATE ALGORITHM=UNDEFINED SQL SECURITY DEFINER VIEW `localcommentview` AS SELECT t.trackedEntityId id, t.attachedTrackedEntityId, t.important, t.`text`,
	    entity.dateCreated, entity.dateModified, entity.dateDeleted, entity.apiCreated, entity.hashValue
FROM localcomment t 
JOIN trackedentity entity ON t.trackedEntityId = entity.id 
;

-- Removing temporary table and create final VIEW structure
DROP TABLE IF EXISTS `usergroupview`;
CREATE ALGORITHM=UNDEFINED SQL SECURITY DEFINER VIEW `usergroupview` AS SELECT t.trackedEntityId id, t.`name`, t.description,
	    entity.dateCreated, entity.dateModified, entity.dateDeleted, entity.apiCreated, entity.hashValue
FROM usergroup t
JOIN trackedentity entity ON t.trackedEntityId = entity.id 
;

-- Removing temporary table and create final VIEW structure
DROP TABLE IF EXISTS `userview`;
CREATE ALGORITHM=UNDEFINED SQL SECURITY DEFINER VIEW `userview` AS SELECT DISTINCT u.onlineEntityId id, u.`name`, u.userIconURL, u.verified, ch.owned,
	    online.dateDeletedOnline, online.unread, online.important, online.suspicious, online.malicious,
	    entity.dateCreated, entity.dateModified, entity.dateDeleted, entity.apiCreated, entity.hashValue
	    
FROM youtubeuser u
JOIN onlineentity online ON u.onlineEntityId = online.trackedEntityId
JOIN trackedentity entity ON online.trackedEntityId = entity.id
LEFT OUTER JOIN youtubecomment c ON u.onlineEntityId = c.userId
LEFT OUTER JOIN youtubechannel ch ON c.channelId = ch.onlineEntityId 
;

-- Removing temporary table and create final VIEW structure
DROP TABLE IF EXISTS `videoview`;
CREATE ALGORITHM=UNDEFINED SQL SECURITY DEFINER VIEW `videoview` AS SELECT entity.trackedEntityId id, entity.unread, entity.important, entity.suspicious, entity.malicious, 
		 tracked.dateCreated, tracked.dateModified, tracked.dateDeleted, tracked.apiCreated, tracked.hashValue,
	    video.channelId channelId, video.title, video.imageURL, 
	    
		videoExtension.categories,
		videoExtension.commentCount, 
		videoExtension.descriptionFileName,
		videoExtension.duration, 	    
		videoExtension.formatId, 
		videoExtension.formatName, 
		videoExtension.formatExtension, 
		videoExtension.formatsFileName, 
		videoExtension.fullTitle, 			
		videoExtension.isAudioOnlyDownload, 
		videoExtension.isDownloaded, 
		videoExtension.isLive, 			
		videoExtension.likeCount,
		videoExtension.liveStatus, 			
		videoExtension.mediaFileName, 			
		videoExtension.subtitlesFileName, 			
		videoExtension.tags, 
		videoExtension.viewCount, 
		videoExtension.wasLive,
		c.subscribed,
		c.owned
	    
FROM youtubevideo video
JOIN youtubechannel c ON video.channelId = c.onlineEntityId 
JOIN youtubevideoextension videoExtension ON video.onlineEntityId = videoExtension.videoId 
JOIN onlineentity entity ON video.onlineEntityId = entity.trackedEntityId
JOIN trackedentity tracked ON entity.trackedEntityId = tracked.id 
;

-- Removing temporary table and create final VIEW structure
DROP TABLE IF EXISTS `youtubearchiverdiskspace`;
CREATE ALGORITHM=UNDEFINED SQL SECURITY DEFINER VIEW `youtubearchiverdiskspace` AS SELECT 
    table_name AS `Table`,
    CAST(ROUND((data_length + index_length + data_free) / 1024 / 1024, 2) AS DOUBLE) AS `TotalMB`
FROM information_schema.TABLES
WHERE table_schema = 'YoutubeArchiver' 
;

/*!40103 SET TIME_ZONE=IFNULL(@OLD_TIME_ZONE, 'system') */;
/*!40101 SET SQL_MODE=IFNULL(@OLD_SQL_MODE, '') */;
/*!40014 SET FOREIGN_KEY_CHECKS=IFNULL(@OLD_FOREIGN_KEY_CHECKS, 1) */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40111 SET SQL_NOTES=IFNULL(@OLD_SQL_NOTES, 1) */;
