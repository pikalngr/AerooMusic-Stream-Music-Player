package com.aeroomusic.provider.ytmusic

import com.aeroomusic.core.model.DetailKind
import com.aeroomusic.core.model.ProviderId
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class InnerTubeParsersTest {

    @Test
    fun parseDurationHandlesMinutesHoursAndGarbage() {
        assertEquals(222_000L, InnerTubeParsers.parseDurationMs("3:42"))
        assertEquals(3_723_000L, InnerTubeParsers.parseDurationMs("1:02:03"))
        assertEquals(0L, InnerTubeParsers.parseDurationMs(""))
        assertEquals(0L, InnerTubeParsers.parseDurationMs("Live"))
    }

    @Test
    fun searchParsesTopSongAlbumPlaylistAndArtistAndDropsUgcVideos() {
        val result = InnerTubeParsers.parseSearch(JSONObject(SEARCH_JSON), "neon lights")

        assertEquals("neon lights", result.query)
        val top = result.top
        assertNotNull(top)
        assertEquals(DetailKind.ARTIST, top!!.kind)
        assertEquals("Kira Vale", top.title)
        assertEquals("UC_artist_top", top.id)
        assertTrue(top.subtitle.startsWith("Artist"))
        assertEquals("https://img/artist_l.jpg", top.coverUrl)

        assertEquals(1, result.tracks.size)
        val song = result.tracks.single()
        assertEquals("vid_song_1", song.id)
        assertEquals(ProviderId.YOUTUBE_MUSIC, song.provider)
        assertEquals("Neon Lights", song.title)
        assertEquals("Kira Vale", song.artist)
        assertEquals("UC_kira", song.artistId)
        assertEquals("Neon Nights", song.album)
        assertEquals("MPREb_album1", song.albumId)
        assertEquals(222_000L, song.durationMs)
        assertEquals("https://img/song1.jpg", song.coverUrl)

        assertEquals(1, result.albums.size)
        val album = result.albums.single()
        assertEquals("MPREb_album2", album.id)
        assertEquals("Midnight Drive", album.title)
        assertEquals("Kira Vale", album.artist)
        assertEquals(2023, album.year)
        assertEquals("https://img/album2.jpg", album.coverUrl)

        assertEquals(1, result.playlists.size)
        val playlist = result.playlists.single()
        assertEquals("PL123", playlist.id)
        assertEquals("Pop Favourites", playlist.title)
        assertEquals("Aero Listener", playlist.owner)

        assertEquals(1, result.artists.size)
        assertEquals("Sunny Side", result.artists.single().name)
        assertEquals("UC_artist_2", result.artists.single().id)
    }

    @Test
    fun homeCollectsPlayableTracksFromCarousels() {
        val feed = InnerTubeParsers.parseHome(JSONObject(HOME_JSON))

        assertEquals("vid_home_1", feed.heroTrack?.id)
        assertEquals(listOf("Song One", "Song Two"), feed.recentlyPlayed.map { it.title })
        assertEquals("Song One", feed.recentlyPlayed.first().title)
        assertEquals("Artist One", feed.recentlyPlayed.first().artist)
        assertEquals("UC_artist_one", feed.recentlyPlayed.first().artistId)
        assertEquals("Album One", feed.recentlyPlayed.first().album)
        assertEquals(200_000L, feed.recentlyPlayed.first().durationMs)
        assertEquals("https://img/home1.jpg", feed.recentlyPlayed.first().coverUrl)
        assertTrue(feed.trending.isNotEmpty())
    }

    @Test
    fun radioSkipsTheAnchorAndParsesBylineAndCover() {
        val tracks = InnerTubeParsers.parseRadio(JSONObject(RADIO_JSON), "anchor_vid")

        assertEquals(listOf("radio_1", "radio_2"), tracks.map { it.id })
        val first = tracks.first()
        assertEquals("Golden Hour", first.title)
        assertEquals("Sunny Side", first.artist)
        assertEquals("UC_sunny", first.artistId)
        assertEquals("Daylight", first.album)
        assertEquals(190_000L, first.durationMs)
        assertEquals("https://img/radio1.jpg", first.coverUrl)

        val second = tracks.last()
        assertEquals("Second Wind", second.title)
        assertEquals("Nina Park", second.artist)
        assertNull(second.album)
        assertEquals(240_000L, second.durationMs)
        assertEquals("https://img/radio2_large.jpg", second.coverUrl)
    }

    @Test
    fun detailParsesHeaderDescriptionCoverAndTracks() {
        val detail = InnerTubeParsers.parseDetail(JSONObject(DETAIL_JSON), DetailKind.PLAYLIST, "PL123")

        assertEquals(DetailKind.PLAYLIST, detail.kind)
        assertEquals("PL123", detail.id)
        assertEquals(ProviderId.YOUTUBE_MUSIC, detail.provider)
        assertEquals("Pop Favourites", detail.title)
        assertEquals("Playlist \u00B7 Aero Listener", detail.subtitle)
        assertEquals("https://img/pl_l.jpg", detail.coverUrl)
        assertEquals("Songs for a sunny afternoon.", detail.description)
        assertEquals(listOf("vid_p1", "vid_p2"), detail.tracks.map { it.id })
        assertEquals("First Track", detail.tracks.first().title)
        assertEquals("Artist A", detail.tracks.first().artist)
        assertEquals(185_000L, detail.tracks.first().durationMs)
        assertEquals("https://img/pl_l.jpg", detail.tracks.first().coverUrl)
    }

    @Test
    fun realWebRemixRowWithDurationInSecondColumnParses() {
        val json = """
        {
          "contents": {
            "tabbedSearchResultsRenderer": {
              "tabs": [{
                "tabRenderer": {
                  "content": {
                    "sectionListRenderer": {
                      "contents": [{
                        "itemSectionRenderer": {
                          "contents": [{
                            "musicResponsiveListItemRenderer": {
                              "playlistItemData": {"videoId": "2r4_efQ2LwA"},
                              "flexColumns": [
                                {"musicResponsiveListItemFlexColumnRenderer": {"text": {"runs": [
                                  {"text": "Teh Hijau"}
                                ]}}},
                                {"musicResponsiveListItemFlexColumnRenderer": {"text": {"runs": [
                                  {"text": "Song"},
                                  {"text": " \u2022 "},
                                  {"text": "3:33"}
                                ]}}},
                                {"musicResponsiveListItemFlexColumnRenderer": {"text": {"runs": [
                                  {"text": "283M plays"}
                                ]}}}
                              ]
                            }
                          }]
                        }
                      }]
                    }
                  }
                }
              }]
            }
          }
        }
        """
        val result = InnerTubeParsers.parseSearch(JSONObject(json), "tulus")
        val song = result.tracks.single()
        assertEquals("Teh Hijau", song.title)
        assertEquals(213_000L, song.durationMs)
        assertEquals("Unknown artist", song.artist)
    }

    private companion object {
        const val SEARCH_JSON = """
        {
          "contents": {
            "tabbedSearchResultsRenderer": {
              "tabs": [{
                "tabRenderer": {
                  "content": {
                    "sectionListRenderer": {
                      "contents": [
                        {
                          "musicCardShelfRenderer": {
                            "title": {"runs": [{"text": "Kira Vale"}]},
                            "subtitle": {"runs": [{"text": "Artist"}, {"text": " · "}, {"text": "1.2M monthly audience"}]},
                            "thumbnail": {"musicThumbnailRenderer": {"thumbnail": {"thumbnails": [
                              {"url": "https://img/artist_s.jpg", "width": 60, "height": 60},
                              {"url": "https://img/artist_l.jpg", "width": 500, "height": 500}
                            ]}}},
                            "navigationEndpoint": {"browseEndpoint": {"browseId": "UC_artist_top", "pageType": "MUSIC_PAGE_TYPE_ARTIST"}}
                          }
                        },
                        {
                          "itemSectionRenderer": {
                            "contents": [
                              {
                                "musicResponsiveListItemRenderer": {
                                  "playlistItemData": {"videoId": "vid_song_1"},
                                  "thumbnail": {"musicThumbnailRenderer": {"thumbnail": {"thumbnails": [
                                    {"url": "https://img/song1.jpg", "width": 544, "height": 544}
                                  ]}}},
                                  "flexColumns": [
                                    {"musicResponsiveListItemFlexColumnRenderer": {"text": {"runs": [{"text": "Neon Lights"}]}}},
                                    {"musicResponsiveListItemFlexColumnRenderer": {"text": {"runs": [
                                      {"text": "Song"},
                                      {"text": " · "},
                                      {"text": "Kira Vale", "navigationEndpoint": {"browseEndpoint": {"browseId": "UC_kira", "pageType": "MUSIC_PAGE_TYPE_ARTIST"}}},
                                      {"text": " · "},
                                      {"text": "Neon Nights", "navigationEndpoint": {"browseEndpoint": {"browseId": "MPREb_album1", "pageType": "MUSIC_PAGE_TYPE_ALBUM"}}},
                                      {"text": " · "},
                                      {"text": "2024"}
                                    ]}}},
                                    {"musicResponsiveListItemFlexColumnRenderer": {"text": {"runs": [{"text": "3:42"}]}}}
                                  ]
                                }
                              },
                              {
                                "musicResponsiveListItemRenderer": {
                                  "playlistItemData": {"videoId": "vid_ugc"},
                                  "flexColumns": [
                                    {"musicResponsiveListItemFlexColumnRenderer": {"text": {"runs": [{"text": "Neon Lights (Live at Home)"}]}}},
                                    {"musicResponsiveListItemFlexColumnRenderer": {"text": {"runs": [{"text": "Video"}, {"text": " · "}, {"text": "Some Vlogger"}]}}},
                                    {"musicResponsiveListItemFlexColumnRenderer": {"text": {"runs": [{"text": "12:01"}]}}}
                                  ]
                                }
                              },
                              {
                                "musicResponsiveListItemRenderer": {
                                  "navigationEndpoint": {"browseEndpoint": {"browseId": "MPREb_album2", "pageType": "MUSIC_PAGE_TYPE_ALBUM"}},
                                  "thumbnail": {"musicThumbnailRenderer": {"thumbnail": {"thumbnails": [{"url": "https://img/album2.jpg"}]}}},
                                  "flexColumns": [
                                    {"musicResponsiveListItemFlexColumnRenderer": {"text": {"runs": [{"text": "Midnight Drive"}]}}},
                                    {"musicResponsiveListItemFlexColumnRenderer": {"text": {"runs": [
                                      {"text": "Album"},
                                      {"text": " · "},
                                      {"text": "Kira Vale", "navigationEndpoint": {"browseEndpoint": {"browseId": "UC_kira", "pageType": "MUSIC_PAGE_TYPE_ARTIST"}}},
                                      {"text": " · "},
                                      {"text": "2023"}
                                    ]}}}
                                  ]
                                }
                              },
                              {
                                "musicResponsiveListItemRenderer": {
                                  "navigationEndpoint": {"browseEndpoint": {"browseId": "VLPL123", "pageType": "MUSIC_PAGE_TYPE_PLAYLIST"}},
                                  "flexColumns": [
                                    {"musicResponsiveListItemFlexColumnRenderer": {"text": {"runs": [{"text": "Pop Favourites"}]}}},
                                    {"musicResponsiveListItemFlexColumnRenderer": {"text": {"runs": [
                                      {"text": "Playlist"}, {"text": " · "}, {"text": "Aero Listener"}, {"text": " · "}, {"text": "50 songs"}
                                    ]}}}
                                  ]
                                }
                              },
                              {
                                "musicResponsiveListItemRenderer": {
                                  "navigationEndpoint": {"browseEndpoint": {"browseId": "UC_artist_2", "pageType": "MUSIC_PAGE_TYPE_ARTIST"}},
                                  "flexColumns": [
                                    {"musicResponsiveListItemFlexColumnRenderer": {"text": {"runs": [{"text": "Sunny Side"}]}}},
                                    {"musicResponsiveListItemFlexColumnRenderer": {"text": {"runs": [{"text": "Artist"}, {"text": " · "}, {"text": "500K monthly audience"}]}}}
                                  ]
                                }
                              }
                            ]
                          }
                        }
                      ]
                    }
                  }
                }
              }]
            }
          }
        }
        """

        const val HOME_JSON = """
        {
          "contents": {
            "singleColumnBrowseResultsRenderer": {
              "tabs": [{
                "tabRenderer": {
                  "content": {
                    "sectionListRenderer": {
                      "contents": [
                        {
                          "musicCarouselShelfRenderer": {
                            "header": {"musicCarouselShelfBasicHeaderRenderer": {"title": {"runs": [{"text": "Song mixes"}]}}},
                            "contents": [
                              {
                                "musicResponsiveListItemRenderer": {
                                  "playlistItemData": {"videoId": "vid_home_1"},
                                  "thumbnail": {"musicThumbnailRenderer": {"thumbnail": {"thumbnails": [{"url": "https://img/home1.jpg"}]}}},
                                  "flexColumns": [
                                    {"musicResponsiveListItemFlexColumnRenderer": {"text": {"runs": [{"text": "Song One"}]}}},
                                    {"musicResponsiveListItemFlexColumnRenderer": {"text": {"runs": [
                                      {"text": "Song"},
                                      {"text": " · "},
                                      {"text": "Artist One", "navigationEndpoint": {"browseEndpoint": {"browseId": "UC_artist_one", "pageType": "MUSIC_PAGE_TYPE_ARTIST"}}},
                                      {"text": " · "},
                                      {"text": "Album One", "navigationEndpoint": {"browseEndpoint": {"browseId": "MPREb_one", "pageType": "MUSIC_PAGE_TYPE_ALBUM"}}}
                                    ]}}},
                                    {"musicResponsiveListItemFlexColumnRenderer": {"text": {"runs": [{"text": "3:20"}]}}}
                                  ]
                                }
                              }
                            ]
                          }
                        },
                        {
                          "musicCarouselShelfRenderer": {
                            "header": {"musicCarouselShelfBasicHeaderRenderer": {"title": {"runs": [{"text": "Feeling happy"}]}}},
                            "contents": [
                              {
                                "musicTwoRowItemRenderer": {
                                  "title": {"runs": [{"text": "Happy Playlist"}]},
                                  "navigationEndpoint": {"browseEndpoint": {"browseId": "VLRDCLAK1", "pageType": "MUSIC_PAGE_TYPE_PLAYLIST"}}
                                }
                              },
                              {
                                "musicResponsiveListItemRenderer": {
                                  "playlistItemData": {"videoId": "vid_home_2"},
                                  "flexColumns": [
                                    {"musicResponsiveListItemFlexColumnRenderer": {"text": {"runs": [{"text": "Song Two"}]}}},
                                    {"musicResponsiveListItemFlexColumnRenderer": {"text": {"runs": [
                                      {"text": "Song"},
                                      {"text": " · "},
                                      {"text": "Artist Two", "navigationEndpoint": {"browseEndpoint": {"browseId": "UC_artist_two", "pageType": "MUSIC_PAGE_TYPE_ARTIST"}}}
                                    ]}}},
                                    {"musicResponsiveListItemFlexColumnRenderer": {"text": {"runs": [{"text": "2:45"}]}}}
                                  ]
                                }
                              }
                            ]
                          }
                        }
                      ]
                    }
                  }
                }
              }]
            }
          }
        }
        """

        const val RADIO_JSON = """
        {
          "contents": {
            "singleColumnMusicWatchNextResultsRenderer": {
              "tabbedRenderer": {
                "watchNextTabbedResultsRenderer": {
                  "tabs": [{
                    "tabRenderer": {
                      "content": {
                        "musicQueueRenderer": {
                          "content": {
                            "playlistPanelRenderer": {
                              "contents": [
                                {
                                  "playlistPanelVideoRenderer": {
                                    "videoId": "anchor_vid",
                                    "selected": true,
                                    "title": {"runs": [{"text": "Neon Lights"}]},
                                    "longBylineText": {"runs": [
                                      {"text": "Kira Vale", "navigationEndpoint": {"browseEndpoint": {"browseId": "UC_kira", "pageType": "MUSIC_PAGE_TYPE_ARTIST"}}},
                                      {"text": " · "}, {"text": "Neon Nights"}, {"text": " · "}, {"text": "2024"}
                                    ]},
                                    "lengthText": {"runs": [{"text": "3:42"}]},
                                    "thumbnail": {"thumbnails": [{"url": "https://img/anchor.jpg"}]}
                                  }
                                },
                                {
                                  "playlistPanelVideoRenderer": {
                                    "videoId": "radio_1",
                                    "title": {"runs": [{"text": "Golden Hour"}]},
                                    "longBylineText": {"runs": [
                                      {"text": "Sunny Side", "navigationEndpoint": {"browseEndpoint": {"browseId": "UC_sunny", "pageType": "MUSIC_PAGE_TYPE_ARTIST"}}},
                                      {"text": " · "}, {"text": "Daylight"}, {"text": " · "}, {"text": "2022"}
                                    ]},
                                    "lengthText": {"runs": [{"text": "3:10"}]},
                                    "thumbnail": {"thumbnails": [{"url": "https://img/radio1.jpg"}]}
                                  }
                                },
                                {
                                  "playlistPanelVideoRenderer": {
                                    "videoId": "radio_2",
                                    "title": {"runs": [{"text": "Second Wind"}]},
                                    "longBylineText": {"runs": [{"text": "Nina Park"}]},
                                    "lengthText": {"runs": [{"text": "4:00"}]},
                                    "thumbnail": {"thumbnails": [
                                      {"url": "https://img/radio2_small.jpg"},
                                      {"url": "https://img/radio2_large.jpg"}
                                    ]}
                                  }
                                }
                              ]
                            }
                          }
                        }
                      }
                    }
                  }]
                }
              }
            }
          }
        }
        """

        const val DETAIL_JSON = """
        {
          "header": {
            "musicDetailHeaderRenderer": {
              "title": {"runs": [{"text": "Pop Favourites"}]},
              "subtitle": {"runs": [{"text": "Playlist"}, {"text": " · "}, {"text": "Aero Listener"}]},
              "description": {"runs": [{"text": "Songs for a sunny afternoon."}]},
              "thumbnail": {"croppedSquareThumbnailRenderer": {"thumbnail": {"thumbnails": [
                {"url": "https://img/pl_s.jpg", "width": 120, "height": 120},
                {"url": "https://img/pl_l.jpg", "width": 544, "height": 544}
              ]}}}
            }
          },
          "contents": {
            "singleColumnBrowseResultsRenderer": {
              "tabs": [{
                "tabRenderer": {
                  "content": {
                    "sectionListRenderer": {
                      "contents": [{
                        "musicShelfRenderer": {
                          "contents": [
                            {
                              "musicResponsiveListItemRenderer": {
                                "playlistItemData": {"videoId": "vid_p1"},
                                "thumbnail": {"musicThumbnailRenderer": {"thumbnail": {"thumbnails": [
                                  {"url": "https://img/pl_l.jpg", "width": 544, "height": 544}
                                ]}}},
                                "flexColumns": [
                                  {"musicResponsiveListItemFlexColumnRenderer": {"text": {"runs": [{"text": "First Track"}]}}},
                                  {"musicResponsiveListItemFlexColumnRenderer": {"text": {"runs": [
                                    {"text": "Song"}, {"text": " · "},
                                    {"text": "Artist A", "navigationEndpoint": {"browseEndpoint": {"browseId": "UC_a", "pageType": "MUSIC_PAGE_TYPE_ARTIST"}}}
                                  ]}}},
                                  {"musicResponsiveListItemFlexColumnRenderer": {"text": {"runs": [{"text": "3:05"}]}}}
                                ]
                              }
                            },
                            {
                              "musicResponsiveListItemRenderer": {
                                "playlistItemData": {"videoId": "vid_p2"},
                                "flexColumns": [
                                  {"musicResponsiveListItemFlexColumnRenderer": {"text": {"runs": [{"text": "Second Track"}]}}},
                                  {"musicResponsiveListItemFlexColumnRenderer": {"text": {"runs": [
                                    {"text": "Song"}, {"text": " · "},
                                    {"text": "Artist B", "navigationEndpoint": {"browseEndpoint": {"browseId": "UC_b", "pageType": "MUSIC_PAGE_TYPE_ARTIST"}}}
                                  ]}}},
                                  {"musicResponsiveListItemFlexColumnRenderer": {"text": {"runs": [{"text": "4:10"}]}}}
                                ]
                              }
                            }
                          ]
                        }
                      }]
                    }
                  }
                }
              }]
            }
          }
        }
        """
    }
}
