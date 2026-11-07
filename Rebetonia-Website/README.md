# Rebetonia Website

## Data Base

This website requires a SQL database.
You can create the required table with this query:
```SQL
CREATE TABLE `Reqs` (
 `id` int(11) NOT NULL AUTO_INCREMENT,
 `trashed` tinyint(1) NOT NULL DEFAULT 0,
 `important` tinyint(1) NOT NULL DEFAULT 0,
 `contact` mediumtext NOT NULL,
 `euros` float NOT NULL,
 `minutes` int(11) NOT NULL,
 `info` mediumtext NOT NULL,
 `trashed_at` datetime DEFAULT NULL,
 PRIMARY KEY (`id`)
) ENGINE=MyISAM AUTO_INCREMENT=157 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
```
