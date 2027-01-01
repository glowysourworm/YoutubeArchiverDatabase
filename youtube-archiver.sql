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

-- Dumping structure for table YoutubeArchiver.channelgroupmap
DROP TABLE IF EXISTS `channelgroupmap`;
CREATE TABLE IF NOT EXISTS `channelgroupmap` (
  `id` varchar(100) NOT NULL,
  `channelId` varchar(100) NOT NULL,
  `groupId` varchar(100) NOT NULL DEFAULT '',
  PRIMARY KEY (`id`),
  KEY `ChannelGroup_Channel_FK` (`channelId`),
  KEY `ChannelGroup_Group_FK` (`groupId`),
  CONSTRAINT `ChannelGroup_Channel_FK` FOREIGN KEY (`channelId`) REFERENCES `youtubechannel` (`id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `ChannelGroup_Group_FK` FOREIGN KEY (`groupId`) REFERENCES `entitygroup` (`id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_uca1400_ai_ci;

-- Data exporting was unselected.

-- Dumping structure for table YoutubeArchiver.chatgroupmap
DROP TABLE IF EXISTS `chatgroupmap`;
CREATE TABLE IF NOT EXISTS `chatgroupmap` (
  `id` varchar(100) NOT NULL,
  `chatId` varchar(100) NOT NULL,
  `groupId` varchar(100) NOT NULL DEFAULT '',
  PRIMARY KEY (`id`),
  KEY `ChatGroup_Chat_FK` (`chatId`),
  KEY `ChatGroup_Group_FK` (`groupId`),
  CONSTRAINT `ChatGroup_Chat_FK` FOREIGN KEY (`chatId`) REFERENCES `youtubechat` (`id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `ChatGroup_Group_FK` FOREIGN KEY (`groupId`) REFERENCES `entitygroup` (`id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_uca1400_ai_ci;

-- Data exporting was unselected.

-- Dumping structure for table YoutubeArchiver.commentgroupmap
DROP TABLE IF EXISTS `commentgroupmap`;
CREATE TABLE IF NOT EXISTS `commentgroupmap` (
  `id` varchar(100) NOT NULL,
  `commentId` varchar(100) NOT NULL,
  `groupId` varchar(100) NOT NULL DEFAULT '',
  PRIMARY KEY (`id`),
  KEY `CommentGroup_Comment_FK` (`commentId`),
  KEY `CommentGroup_Group_FK` (`groupId`),
  CONSTRAINT `CommentGroup_Comment_FK` FOREIGN KEY (`commentId`) REFERENCES `youtubecomment` (`id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `CommentGroup_Group_FK` FOREIGN KEY (`groupId`) REFERENCES `entitygroup` (`id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_uca1400_ai_ci;

-- Data exporting was unselected.

-- Dumping structure for table YoutubeArchiver.entitygroup
DROP TABLE IF EXISTS `entitygroup`;
CREATE TABLE IF NOT EXISTS `entitygroup` (
  `id` varchar(100) NOT NULL,
  `parentId` varchar(100) DEFAULT NULL,
  `typeId` varchar(100) NOT NULL,
  `name` varchar(100) NOT NULL,
  `description` varchar(1000) DEFAULT NULL,
  `searchJson` longtext DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `EntityGroup_EntityGroupType_FK` (`typeId`),
  KEY `EntityGroup_EntityGroup_FK` (`parentId`),
  CONSTRAINT `EntityGroup_EntityGroupType_FK` FOREIGN KEY (`typeId`) REFERENCES `entitygrouptype` (`id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `EntityGroup_EntityGroup_FK` FOREIGN KEY (`parentId`) REFERENCES `entitygroup` (`id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_uca1400_ai_ci;

-- Data exporting was unselected.

-- Dumping structure for table YoutubeArchiver.entitygrouptype
DROP TABLE IF EXISTS `entitygrouptype`;
CREATE TABLE IF NOT EXISTS `entitygrouptype` (
  `id` varchar(100) NOT NULL,
  `name` varchar(100) NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_uca1400_ai_ci;

-- Data exporting was unselected.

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

-- Dumping structure for table YoutubeArchiver.searchfilter
DROP TABLE IF EXISTS `searchfilter`;
CREATE TABLE IF NOT EXISTS `searchfilter` (
  `id` varchar(100) NOT NULL,
  `name` varchar(50) NOT NULL,
  `filterJson` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL CHECK (json_valid(`filterJson`)),
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_uca1400_ai_ci;

-- Data exporting was unselected.

-- Dumping structure for table YoutubeArchiver.servicerunnerchannel
DROP TABLE IF EXISTS `servicerunnerchannel`;
CREATE TABLE IF NOT EXISTS `servicerunnerchannel` (
  `id` varchar(100) NOT NULL,
  `channelId` varchar(100) NOT NULL DEFAULT '',
  `attemptFrequencySeconds` int(11) NOT NULL,
  `averageTimeSeconds` double NOT NULL,
  `attemptCount` int(11) NOT NULL,
  `attemptRetryCount` int(11) NOT NULL,
  `attemptMaxRetries` int(11) NOT NULL,
  `includeVideoRunners` bit(1) NOT NULL,
  `lastRunDate` datetime DEFAULT NULL,
  `lastResult` bit(1) DEFAULT b'0',
  `lastResultMessage` varchar(1000) DEFAULT '0',
  `lastRunTime` time DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `ServiceRunnerChannel_Channel_FK` (`channelId`),
  CONSTRAINT `ServiceRunnerChannel_Channel_FK` FOREIGN KEY (`channelId`) REFERENCES `youtubechannel` (`id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_uca1400_ai_ci COMMENT='Table for running a service for channels';

-- Data exporting was unselected.

-- Dumping structure for table YoutubeArchiver.servicerunnervideo
DROP TABLE IF EXISTS `servicerunnervideo`;
CREATE TABLE IF NOT EXISTS `servicerunnervideo` (
  `id` varchar(100) NOT NULL,
  `videoId` varchar(100) NOT NULL COMMENT 'ID of the OnlineEntity target',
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
  `videoFormatId` varchar(20) DEFAULT '',
  `subtitleLanguage` varchar(20) DEFAULT NULL,
  `subtitleFormat` varchar(20) DEFAULT NULL,
  `lastRunDate` datetime DEFAULT NULL,
  `lastResult` bit(1) DEFAULT b'0',
  `lastResultMessage` varchar(1000) DEFAULT '0',
  `lastRunTime` time DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `ServiceRunnerVideo_Video_FK` (`videoId`),
  CONSTRAINT `ServiceRunnerVideo_Video_FK` FOREIGN KEY (`videoId`) REFERENCES `youtubevideo` (`id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_uca1400_ai_ci COMMENT='Table for running a service for videos using yt-dlp in the Youtube Archiver';

-- Data exporting was unselected.

-- Dumping structure for table YoutubeArchiver.usergroupmap
DROP TABLE IF EXISTS `usergroupmap`;
CREATE TABLE IF NOT EXISTS `usergroupmap` (
  `id` varchar(100) NOT NULL,
  `userId` varchar(100) NOT NULL,
  `groupId` varchar(100) NOT NULL DEFAULT '',
  PRIMARY KEY (`id`),
  KEY `UserGroup_User_FK` (`userId`),
  KEY `UserGroup_Group_FK` (`groupId`),
  CONSTRAINT `UserGroup_Group_FK` FOREIGN KEY (`groupId`) REFERENCES `entitygroup` (`id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `UserGroup_User_FK` FOREIGN KEY (`userId`) REFERENCES `youtubeuser` (`id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_uca1400_ai_ci COMMENT='Maps users to user groups (many to many)';

-- Data exporting was unselected.

-- Dumping structure for table YoutubeArchiver.videogroupmap
DROP TABLE IF EXISTS `videogroupmap`;
CREATE TABLE IF NOT EXISTS `videogroupmap` (
  `id` varchar(100) NOT NULL,
  `videoId` varchar(100) NOT NULL,
  `groupId` varchar(100) NOT NULL DEFAULT '',
  PRIMARY KEY (`id`),
  KEY `VideoGroup_Video_FK` (`videoId`),
  KEY `VideoGroup_Group_FK` (`groupId`),
  CONSTRAINT `VideoGroup_Group_FK` FOREIGN KEY (`groupId`) REFERENCES `entitygroup` (`id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `VideoGroup_Video_FK` FOREIGN KEY (`videoId`) REFERENCES `youtubevideo` (`id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_uca1400_ai_ci;

-- Data exporting was unselected.

-- Dumping structure for table YoutubeArchiver.youtubechannel
DROP TABLE IF EXISTS `youtubechannel`;
CREATE TABLE IF NOT EXISTS `youtubechannel` (
  `id` varchar(100) NOT NULL,
  `name` varchar(100) NOT NULL,
  `title` varchar(500) NOT NULL,
  `thumbnailURL` varchar(3000) DEFAULT NULL,
  `bannerURL` varchar(3000) DEFAULT NULL,
  `description` varchar(6000) DEFAULT NULL,
  `followerCount` int(11) NOT NULL,
  `verified` bit(1) NOT NULL,
  `subscribed` bit(1) NOT NULL,
  `owned` bit(1) NOT NULL,
  `dateDeletedOnline` datetime DEFAULT NULL,
  `dateCreated` datetime NOT NULL,
  `dateModified` datetime NOT NULL,
  `dateDeleted` datetime DEFAULT NULL,
  `hashValue` varchar(50) NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_uca1400_ai_ci;

-- Data exporting was unselected.

-- Dumping structure for table YoutubeArchiver.youtubechanneloffline
DROP TABLE IF EXISTS `youtubechanneloffline`;
CREATE TABLE IF NOT EXISTS `youtubechanneloffline` (
  `channelId` varchar(100) NOT NULL,
  `note` varchar(1000) DEFAULT NULL,
  `unread` bit(1) NOT NULL,
  `important` bit(1) NOT NULL,
  `suspicious` bit(1) NOT NULL,
  `malicious` bit(1) NOT NULL,
  PRIMARY KEY (`channelId`),
  CONSTRAINT `ChannelOffline_Channel_FK` FOREIGN KEY (`channelId`) REFERENCES `youtubechannel` (`id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_uca1400_ai_ci COMMENT='Offline data for youtubechannel:  local comments, attachments, etc...';

-- Data exporting was unselected.

-- Dumping structure for table YoutubeArchiver.youtubechat
DROP TABLE IF EXISTS `youtubechat`;
CREATE TABLE IF NOT EXISTS `youtubechat` (
  `id` varchar(100) NOT NULL,
  `videoId` varchar(100) NOT NULL,
  `userChannelId` varchar(100) DEFAULT NULL,
  `userSimpleName` varchar(100) NOT NULL,
  `userImageUrl` varchar(3000) DEFAULT NULL,
  `postedTimestamp` timestamp NULL DEFAULT NULL,
  `videoTimestamp` timestamp NULL DEFAULT NULL,
  `message` varchar(300) NOT NULL,
  `dateDeletedOnline` datetime DEFAULT NULL,
  `dateCreated` datetime NOT NULL,
  `dateModified` datetime NOT NULL,
  `dateDeleted` datetime DEFAULT NULL,
  `hashValue` varchar(50) NOT NULL,
  PRIMARY KEY (`id`),
  KEY `Chat_Video_FK` (`videoId`),
  KEY `Chat_Channel_FK` (`userChannelId`),
  CONSTRAINT `Chat_Channel_FK` FOREIGN KEY (`userChannelId`) REFERENCES `youtubechannel` (`id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `Chat_Video_FK` FOREIGN KEY (`videoId`) REFERENCES `youtubevideo` (`id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_uca1400_ai_ci COMMENT='Chat message from a live chat session';

-- Data exporting was unselected.

-- Dumping structure for table YoutubeArchiver.youtubechatoffline
DROP TABLE IF EXISTS `youtubechatoffline`;
CREATE TABLE IF NOT EXISTS `youtubechatoffline` (
  `chatId` varchar(100) NOT NULL,
  `note` varchar(1000) DEFAULT NULL,
  `unread` bit(1) NOT NULL,
  `important` bit(1) NOT NULL,
  `suspicious` bit(1) NOT NULL,
  `malicious` bit(1) NOT NULL,
  PRIMARY KEY (`chatId`),
  CONSTRAINT `ChatOffline_Chat_FK` FOREIGN KEY (`chatId`) REFERENCES `youtubechat` (`id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_uca1400_ai_ci COMMENT='Offline data about youtubechat:  comments, attachments, etc...';

-- Data exporting was unselected.

-- Dumping structure for table YoutubeArchiver.youtubecomment
DROP TABLE IF EXISTS `youtubecomment`;
CREATE TABLE IF NOT EXISTS `youtubecomment` (
  `id` varchar(100) NOT NULL DEFAULT '',
  `parentId` varchar(100) DEFAULT NULL,
  `userId` varchar(100) NOT NULL,
  `channelId` varchar(100) NOT NULL,
  `videoId` varchar(100) NOT NULL DEFAULT '',
  `isFavorited` bit(1) NOT NULL,
  `isPinned` bit(1) NOT NULL,
  `likeCount` int(11) NOT NULL DEFAULT 0,
  `text` varchar(10000) DEFAULT NULL,
  `dateDeletedOnline` datetime DEFAULT NULL,
  `dateCreated` datetime NOT NULL,
  `dateModified` datetime NOT NULL,
  `dateDeleted` datetime DEFAULT NULL,
  `hashValue` varchar(50) NOT NULL,
  PRIMARY KEY (`id`),
  KEY `Comment_Comment_FK` (`parentId`),
  KEY `Comment_User_FK` (`userId`),
  KEY `Comment_Channel_FK` (`channelId`),
  KEY `Comment_Video_FK` (`videoId`),
  CONSTRAINT `Comment_Channel_FK` FOREIGN KEY (`channelId`) REFERENCES `youtubechannel` (`id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `Comment_Comment_FK` FOREIGN KEY (`parentId`) REFERENCES `youtubecomment` (`id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `Comment_User_FK` FOREIGN KEY (`userId`) REFERENCES `youtubeuser` (`id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `Comment_Video_FK` FOREIGN KEY (`videoId`) REFERENCES `youtubevideo` (`id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_uca1400_ai_ci COMMENT='This table is a combination of youtube comment / comment thread fields; and data to be used locally. The youtube ETag field is a youtube fingerprint that also shows if the comment was modified. The rest of the foreign key relationships are for local tables. API created comments imply that the associated user was parsed out of the comment data from the browser; and the created date corresponds to the date that the comment was parsed.';

-- Data exporting was unselected.

-- Dumping structure for table YoutubeArchiver.youtubecommenthistorical
DROP TABLE IF EXISTS `youtubecommenthistorical`;
CREATE TABLE IF NOT EXISTS `youtubecommenthistorical` (
  `id` varchar(100) NOT NULL DEFAULT '',
  `commentId` varchar(100) NOT NULL,
  `text` varchar(10000) DEFAULT NULL,
  `dateCreated` datetime NOT NULL,
  PRIMARY KEY (`id`),
  KEY `CommentHistorical_Comment_FK` (`commentId`),
  CONSTRAINT `CommentHistorical_Comment_FK` FOREIGN KEY (`commentId`) REFERENCES `youtubecomment` (`id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_uca1400_ai_ci;

-- Data exporting was unselected.

-- Dumping structure for table YoutubeArchiver.youtubecommentoffline
DROP TABLE IF EXISTS `youtubecommentoffline`;
CREATE TABLE IF NOT EXISTS `youtubecommentoffline` (
  `commentId` varchar(100) NOT NULL,
  `note` varchar(1000) DEFAULT NULL,
  `unread` bit(1) NOT NULL,
  `important` bit(1) NOT NULL,
  `suspicious` bit(1) NOT NULL,
  `malicious` bit(1) NOT NULL,
  PRIMARY KEY (`commentId`),
  CONSTRAINT `CommentOffline_Comment_FK` FOREIGN KEY (`commentId`) REFERENCES `youtubecomment` (`id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_uca1400_ai_ci;

-- Data exporting was unselected.

-- Dumping structure for table YoutubeArchiver.youtubeuser
DROP TABLE IF EXISTS `youtubeuser`;
CREATE TABLE IF NOT EXISTS `youtubeuser` (
  `id` varchar(100) NOT NULL,
  `name` varchar(100) NOT NULL,
  `userIconURL` varchar(3000) DEFAULT NULL,
  `verified` bit(1) NOT NULL,
  `owned` bit(1) NOT NULL,
  `dateDeletedOnline` datetime DEFAULT NULL,
  `dateCreated` datetime NOT NULL,
  `dateModified` datetime NOT NULL,
  `dateDeleted` datetime DEFAULT NULL,
  `hashValue` varchar(50) NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_uca1400_ai_ci COMMENT='This is a local collection of user data based on return values from the youtube google api.';

-- Data exporting was unselected.

-- Dumping structure for table YoutubeArchiver.youtubeuserchannelmap
DROP TABLE IF EXISTS `youtubeuserchannelmap`;
CREATE TABLE IF NOT EXISTS `youtubeuserchannelmap` (
  `id` varchar(100) NOT NULL,
  `userId` varchar(100) NOT NULL,
  `channelId` varchar(100) NOT NULL,
  PRIMARY KEY (`id`),
  KEY `UserChannel_User_FK` (`userId`),
  KEY `UserChannel_Channel_FK` (`channelId`),
  CONSTRAINT `UserChannel_Channel_FK` FOREIGN KEY (`channelId`) REFERENCES `youtubechannel` (`id`) ON DELETE NO ACTION ON UPDATE NO ACTION,
  CONSTRAINT `UserChannel_User_FK` FOREIGN KEY (`userId`) REFERENCES `youtubeuser` (`id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_uca1400_ai_ci;

-- Data exporting was unselected.

-- Dumping structure for table YoutubeArchiver.youtubeuseroffline
DROP TABLE IF EXISTS `youtubeuseroffline`;
CREATE TABLE IF NOT EXISTS `youtubeuseroffline` (
  `userId` varchar(100) NOT NULL,
  `note` varchar(1000) DEFAULT NULL,
  `unread` bit(1) NOT NULL,
  `important` bit(1) NOT NULL,
  `suspicious` bit(1) NOT NULL,
  `malicious` bit(1) NOT NULL,
  PRIMARY KEY (`userId`),
  CONSTRAINT `UserOffline_User_FK` FOREIGN KEY (`userId`) REFERENCES `youtubeuser` (`id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_uca1400_ai_ci;

-- Data exporting was unselected.

-- Dumping structure for table YoutubeArchiver.youtubevideo
DROP TABLE IF EXISTS `youtubevideo`;
CREATE TABLE IF NOT EXISTS `youtubevideo` (
  `id` varchar(100) NOT NULL,
  `channelId` varchar(100) NOT NULL,
  `title` varchar(100) NOT NULL,
  `imageURL` varchar(3000) DEFAULT NULL,
  `owned` bit(1) NOT NULL,
  `subscribed` bit(1) NOT NULL,
  `dateDeletedOnline` datetime DEFAULT NULL,
  `dateCreated` datetime NOT NULL,
  `dateModified` datetime NOT NULL,
  `dateDeleted` datetime DEFAULT NULL,
  `hashValue` varchar(50) NOT NULL,
  PRIMARY KEY (`id`),
  KEY `Video_Channel_FK` (`channelId`),
  CONSTRAINT `Video_Channel_FK` FOREIGN KEY (`channelId`) REFERENCES `youtubechannel` (`id`) ON DELETE NO ACTION ON UPDATE NO ACTION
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
  CONSTRAINT `VideoExtension_Video_FK` FOREIGN KEY (`videoId`) REFERENCES `youtubevideo` (`id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_uca1400_ai_ci COMMENT='Extended properties for youtube video entities';

-- Data exporting was unselected.

-- Dumping structure for table YoutubeArchiver.youtubevideooffline
DROP TABLE IF EXISTS `youtubevideooffline`;
CREATE TABLE IF NOT EXISTS `youtubevideooffline` (
  `videoId` varchar(100) NOT NULL,
  `note` varchar(1000) DEFAULT NULL,
  `unread` bit(1) NOT NULL,
  `important` bit(1) NOT NULL,
  `suspicious` bit(1) NOT NULL,
  `malicious` bit(1) NOT NULL,
  PRIMARY KEY (`videoId`),
  CONSTRAINT `VideoOffline_Video_FK` FOREIGN KEY (`videoId`) REFERENCES `youtubevideo` (`id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_uca1400_ai_ci;

-- Data exporting was unselected.

-- Dumping structure for view YoutubeArchiver.channelview
DROP VIEW IF EXISTS `channelview`;
-- Creating temporary table to overcome VIEW dependency errors
CREATE TABLE `channelview` (
	`id` VARCHAR(1) NOT NULL COLLATE 'utf8mb4_uca1400_ai_ci',
	`name` VARCHAR(1) NOT NULL COLLATE 'utf8mb4_uca1400_ai_ci',
	`title` VARCHAR(1) NOT NULL COLLATE 'utf8mb4_uca1400_ai_ci',
	`thumbnailURL` VARCHAR(1) NULL COLLATE 'utf8mb4_uca1400_ai_ci',
	`bannerURL` VARCHAR(1) NULL COLLATE 'utf8mb4_uca1400_ai_ci',
	`description` VARCHAR(1) NULL COLLATE 'utf8mb4_uca1400_ai_ci',
	`followerCount` INT(11) NOT NULL,
	`verified` BIT(1) NOT NULL,
	`subscribed` BIT(1) NOT NULL,
	`owned` BIT(1) NOT NULL,
	`dateDeletedOnline` DATETIME NULL,
	`dateCreated` DATETIME NOT NULL,
	`dateModified` DATETIME NOT NULL,
	`dateDeleted` DATETIME NULL,
	`hashValue` VARCHAR(1) NOT NULL COLLATE 'utf8mb4_uca1400_ai_ci',
	`channelOwnerId` VARCHAR(1) NULL COLLATE 'utf8mb4_uca1400_ai_ci',
	`channelOwnerName` VARCHAR(1) NULL COLLATE 'utf8mb4_uca1400_ai_ci',
	`channelOwnerIconURL` VARCHAR(1) NULL COLLATE 'utf8mb4_uca1400_ai_ci',
	`note` VARCHAR(1) NULL COLLATE 'utf8mb4_uca1400_ai_ci',
	`unread` BIT(1) NOT NULL,
	`important` BIT(1) NOT NULL,
	`suspicious` BIT(1) NOT NULL,
	`malicious` BIT(1) NOT NULL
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
	`isFavorited` BIT(1) NOT NULL,
	`isPinned` BIT(1) NOT NULL,
	`likeCount` INT(11) NOT NULL,
	`text` VARCHAR(1) NULL COLLATE 'utf8mb4_uca1400_ai_ci',
	`dateDeletedOnline` DATETIME NULL,
	`dateCreated` DATETIME NOT NULL,
	`dateModified` DATETIME NOT NULL,
	`dateDeleted` DATETIME NULL,
	`hashValue` VARCHAR(1) NOT NULL COLLATE 'utf8mb4_uca1400_ai_ci',
	`userName` VARCHAR(1) NOT NULL COLLATE 'utf8mb4_uca1400_ai_ci',
	`userIconURL` VARCHAR(1) NULL COLLATE 'utf8mb4_uca1400_ai_ci',
	`unread` BIT(1) NOT NULL,
	`important` BIT(1) NOT NULL,
	`suspicious` BIT(1) NOT NULL,
	`malicious` BIT(1) NOT NULL,
	`note` VARCHAR(1) NULL COLLATE 'utf8mb4_uca1400_ai_ci'
);

-- Dumping structure for view YoutubeArchiver.groupview
DROP VIEW IF EXISTS `groupview`;
-- Creating temporary table to overcome VIEW dependency errors
CREATE TABLE `groupview` (
	`id` VARCHAR(1) NOT NULL COLLATE 'utf8mb4_uca1400_ai_ci',
	`type` VARCHAR(1) NOT NULL COLLATE 'utf8mb4_uca1400_ai_ci',
	`name` VARCHAR(1) NOT NULL COLLATE 'utf8mb4_uca1400_ai_ci',
	`description` VARCHAR(1) NULL COLLATE 'utf8mb4_uca1400_ai_ci'
);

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
	`dateCreated` DATETIME NOT NULL,
	`dateModified` DATETIME NOT NULL,
	`dateDeleted` DATETIME NULL,
	`hashValue` VARCHAR(1) NOT NULL COLLATE 'utf8mb4_uca1400_ai_ci',
	`note` VARCHAR(1) NULL COLLATE 'utf8mb4_uca1400_ai_ci',
	`unread` BIT(1) NOT NULL,
	`important` BIT(1) NOT NULL,
	`suspicious` BIT(1) NOT NULL,
	`malicious` BIT(1) NOT NULL
);

-- Dumping structure for view YoutubeArchiver.userview
DROP VIEW IF EXISTS `userview`;
-- Creating temporary table to overcome VIEW dependency errors
CREATE TABLE `userview` (
	`id` VARCHAR(1) NOT NULL COLLATE 'utf8mb4_uca1400_ai_ci',
	`name` VARCHAR(1) NOT NULL COLLATE 'utf8mb4_uca1400_ai_ci',
	`userIconURL` VARCHAR(1) NULL COLLATE 'utf8mb4_uca1400_ai_ci',
	`verified` BIT(1) NOT NULL,
	`owned` BIT(1) NOT NULL,
	`dateDeletedOnline` DATETIME NULL,
	`dateCreated` DATETIME NOT NULL,
	`dateModified` DATETIME NOT NULL,
	`dateDeleted` DATETIME NULL,
	`hashValue` VARCHAR(1) NOT NULL COLLATE 'utf8mb4_uca1400_ai_ci',
	`note` VARCHAR(1) NULL COLLATE 'utf8mb4_uca1400_ai_ci',
	`unread` BIT(1) NOT NULL,
	`important` BIT(1) NOT NULL,
	`suspicious` BIT(1) NOT NULL,
	`malicious` BIT(1) NOT NULL
);

-- Dumping structure for view YoutubeArchiver.videoview
DROP VIEW IF EXISTS `videoview`;
-- Creating temporary table to overcome VIEW dependency errors
CREATE TABLE `videoview` (
	`id` VARCHAR(1) NOT NULL COLLATE 'utf8mb4_uca1400_ai_ci',
	`channelId` VARCHAR(1) NOT NULL COLLATE 'utf8mb4_uca1400_ai_ci',
	`title` VARCHAR(1) NOT NULL COLLATE 'utf8mb4_uca1400_ai_ci',
	`imageURL` VARCHAR(1) NULL COLLATE 'utf8mb4_uca1400_ai_ci',
	`owned` BIT(1) NOT NULL,
	`subscribed` BIT(1) NOT NULL,
	`dateDeletedOnline` DATETIME NULL,
	`dateCreated` DATETIME NOT NULL,
	`dateModified` DATETIME NOT NULL,
	`dateDeleted` DATETIME NULL,
	`hashValue` VARCHAR(1) NOT NULL COLLATE 'utf8mb4_uca1400_ai_ci',
	`fullTitle` VARCHAR(1) NULL COLLATE 'utf8mb4_uca1400_ai_ci',
	`duration` TIME NULL,
	`viewCount` INT(11) NULL,
	`likeCount` INT(11) NULL,
	`commentCount` INT(11) NULL,
	`isLive` BIT(1) NULL,
	`wasLive` BIT(1) NULL,
	`isDownloaded` BIT(1) NULL,
	`isAudioOnlyDownload` BIT(1) NULL,
	`categories` VARCHAR(1) NULL COLLATE 'utf8mb4_uca1400_ai_ci',
	`tags` VARCHAR(1) NULL COLLATE 'utf8mb4_uca1400_ai_ci',
	`liveStatus` VARCHAR(1) NULL COLLATE 'utf8mb4_uca1400_ai_ci',
	`formatId` VARCHAR(1) NULL COLLATE 'utf8mb4_uca1400_ai_ci',
	`formatName` VARCHAR(1) NULL COLLATE 'utf8mb4_uca1400_ai_ci',
	`formatExtension` VARCHAR(1) NULL COLLATE 'utf8mb4_uca1400_ai_ci',
	`mediaFileName` VARCHAR(1) NULL COLLATE 'utf8mb4_uca1400_ai_ci',
	`descriptionFileName` VARCHAR(1) NULL COLLATE 'utf8mb4_uca1400_ai_ci',
	`formatsFileName` VARCHAR(1) NULL COLLATE 'utf8mb4_uca1400_ai_ci',
	`subtitlesFileName` VARCHAR(1) NULL COLLATE 'utf8mb4_uca1400_ai_ci',
	`note` VARCHAR(1) NULL COLLATE 'utf8mb4_uca1400_ai_ci',
	`unread` BIT(1) NOT NULL,
	`important` BIT(1) NOT NULL,
	`suspicious` BIT(1) NOT NULL,
	`malicious` BIT(1) NOT NULL
);

-- Dumping structure for view YoutubeArchiver.youtubearchiverdiskspace
DROP VIEW IF EXISTS `youtubearchiverdiskspace`;
-- Creating temporary table to overcome VIEW dependency errors
CREATE TABLE `youtubearchiverdiskspace` (
	`Table` VARCHAR(1) NOT NULL COLLATE 'utf8mb3_general_ci',
	`TotalMB` DOUBLE NULL
);

-- Dumping structure for procedure YoutubeArchiver.DeleteChannel
DROP PROCEDURE IF EXISTS `DeleteChannel`;
DELIMITER //
CREATE PROCEDURE `DeleteChannel`(
	IN `ChannelId` VARCHAR(50)
)
BEGIN

-- Temp Table (drop)
DROP TEMPORARY TABLE IF EXISTS channel_videos;
DROP TEMPORARY TABLE IF EXISTS channel_comments;
DROP TEMPORARY TABLE IF EXISTS channel_chats;

-- Temp Table (Channel videos)
CREATE TEMPORARY TABLE channel_videos AS SELECT * FROM youtubevideo v WHERE v.channelId = ChannelId;
CREATE TEMPORARY TABLE channel_comments AS SELECT * FROM youtubecomment c JOIN channel_videos v ON v.id = c.videoId WHERE v.channelId = ChannelId;
CREATE TEMPORARY TABLE channel_chats AS SELECT * FROM youtubechat c JOIN channel_videos v ON v.id = c.videoId WHERE v.channelId = ChannelId;

-- Channel
UPDATE youtubechannel c SET c.dateDeleted = NOW() WHERE c.id = ChannelId;

-- Video(s)
UPDATE youtubevideo v SET v.dateDeleted = NOW() WHERE v.channelId = ChannelId;

-- Comment(s)
UPDATE youtubecomment c JOIN channel_videos v ON v.id = c.videoId SET t.deletedDate = NOW();

-- Live Chat(s)
UPDATE youtubechat c JOIN channel_videos v ON v.id = c.videoId SET t.deletedDate = NOW();

-- Channel Group(s)
DELETE FROM channelgroupmap map WHERE map.channelId = ChannelId;

-- Video Group(s)
DELETE FROM videogroupmap map WHERE map.videoId IN (SELECT v.id FROM channel_videos v);

-- Comment Group(s)
DELETE FROM commentgroupmap map WHERE map.commentId IN (SELECT c.id FROM channel_comments c);

-- Chat Group(s)
DELETE FROM chatgroupmap map WHERE map.chatId IN (SELECT c.id FROM channel_chats c);

-- Service Runner Log(s)
DELETE FROM servicerunnerlog s WHERE s.serviceRunnerVideoId IN (SELECT v.id FROM channel_videos v);

-- Service Runner(s)
DELETE FROM servicerunnervideo s WHERE s.videoId IN (SELECT v.id FROM channel_videos v);

-- Clean up before exiting
DROP TEMPORARY TABLE IF EXISTS channel_videos;
DROP TEMPORARY TABLE IF EXISTS channel_comments;
DROP TEMPORARY TABLE IF EXISTS channel_chats;

END//
DELIMITER ;

-- Dumping structure for procedure YoutubeArchiver.DeleteVideo
DROP PROCEDURE IF EXISTS `DeleteVideo`;
DELIMITER //
CREATE PROCEDURE `DeleteVideo`(
	IN `VideoId` VARCHAR(50)
)
BEGIN

-- Temp Table (drop)
DROP TEMPORARY TABLE IF EXISTS video_comments;
DROP TEMPORARY TABLE IF EXISTS video_chats;

-- Temp Table (Channel videos)
CREATE TEMPORARY TABLE video_comments AS SELECT * FROM youtubecomment c WHERE c.videoId = VideoId;
CREATE TEMPORARY TABLE video_chats AS SELECT * FROM youtubechat c WHERE c.videoId = VideoId;

-- Comments
UPDATE youtubecomment c SET c.dateDeleted = NOW() WHERE c.videoId = VideoId;

-- Live Chats
UPDATE youtubechat c SET c.dateDeleted = NOW() WHERE c.videoId = VideoId;

-- Video
UPDATE youtubevideo v SET v.dateDeleted = NOW() WHERE v.id = VideoId;

-- Video Group(s)
DELETE FROM videogroupmap map WHERE map.videoId = VideoId;

-- Comment Group(s)
DELETE FROM commentgroupmap map WHERE map.commentId IN (SELECT c.id FROM video_comments c);

-- Chat Group(s)
DELETE FROM chatgroupmap map WHERE map.chatId IN (SELECT c.id FROM video_chats c);

-- Service Runner Log(s)
DELETE FROM servicerunnerlog s WHERE s.serviceRunnerVideoId = VideoId;

-- Service Runner(s)
DELETE FROM servicerunnervideo s WHERE s.videoId = VideoId;

-- Temp Table (cleanup)
DROP TEMPORARY TABLE IF EXISTS video_comments;
DROP TEMPORARY TABLE IF EXISTS video_chats;

END//
DELIMITER ;

-- Removing temporary table and create final VIEW structure
DROP TABLE IF EXISTS `channelview`;
CREATE ALGORITHM=UNDEFINED SQL SECURITY DEFINER VIEW `channelview` AS WITH temp AS
(
	SELECT DISTINCT map.channelId, u.id 'userId', u.userIconURL, u.`name`,
	ROW_NUMBER() OVER (PARTITION BY map.channelId ORDER BY map.channelId DESC) AS 'rowNumber'
	
	FROM youtubeuserchannelmap map
	JOIN youtubeuser u ON u.id = map.userId
)


SELECT yc.*, 
		 temp.userId 'channelOwnerId', 
		 temp.`name` 'channelOwnerName', 
		 temp.userIconURL 'channelOwnerIconURL', 
		 offline.note, offline.unread, offline.important, 
		 offline.suspicious, offline.malicious
		 
FROM youtubechannel yc 
JOIN youtubechanneloffline offline ON yc.id = offline.channelId 
LEFT JOIN temp ON temp.channelId = yc.id AND temp.rowNumber = 1 
;

-- Removing temporary table and create final VIEW structure
DROP TABLE IF EXISTS `commentview`;
CREATE ALGORITHM=UNDEFINED SQL SECURITY DEFINER VIEW `commentview` AS SELECT c.*, u.`name` userName, u.userIconURL, offline.unread, offline.important, offline.suspicious, offline.malicious, offline.note

FROM youtubecomment c 
JOIN youtubecommentoffline offline ON c.id = offline.commentId 
JOIN youtubeuser u ON u.id = c.userId 
;

-- Removing temporary table and create final VIEW structure
DROP TABLE IF EXISTS `groupview`;
CREATE ALGORITHM=UNDEFINED SQL SECURITY DEFINER VIEW `groupview` AS SELECT t.id, t.`name` AS 'type',  g.`name`, g.`description`

FROM entitygroup g
JOIN entitygrouptype t ON t.id = g.typeId 
;

-- Removing temporary table and create final VIEW structure
DROP TABLE IF EXISTS `livechatview`;
CREATE ALGORITHM=UNDEFINED SQL SECURITY DEFINER VIEW `livechatview` AS SELECT c.*, offline.note, offline.unread, offline.important, offline.suspicious, offline.malicious
FROM youtubechat c
JOIN youtubechatoffline offline ON c.id = offline.chatId 
;

-- Removing temporary table and create final VIEW structure
DROP TABLE IF EXISTS `userview`;
CREATE ALGORITHM=UNDEFINED SQL SECURITY DEFINER VIEW `userview` AS SELECT u.*, offline.note, offline.unread, offline.important, offline.suspicious, offline.malicious
	    
FROM youtubeuser u 
JOIN youtubeuseroffline offline ON u.id = offline.userId 
;

-- Removing temporary table and create final VIEW structure
DROP TABLE IF EXISTS `videoview`;
CREATE ALGORITHM=UNDEFINED SQL SECURITY DEFINER VIEW `videoview` AS SELECT v.*, e.fullTitle, e.duration, e.viewCount, e.likeCount, e.commentCount, e.isLive,
 		 e.wasLive, e.isDownloaded, e.isAudioOnlyDownload, e.categories, e.tags, e.liveStatus, 
		 e.formatId, e.formatName, e.formatExtension, e.mediaFileName, e.descriptionFileName, 
		 e.formatsFileName, e.subtitlesFileName, offline.note, offline.unread, offline.important, 
		 offline.suspicious, offline.malicious
	    
FROM youtubevideo v 
JOIN youtubevideooffline offline ON v.id = offline.videoId
JOIN youtubevideoextension e ON e.videoId = v.id 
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
