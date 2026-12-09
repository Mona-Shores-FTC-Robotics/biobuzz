{
  "version": "2.0.0",
  "timestamp": "2026-12-09T11:17:23.000Z",
  "startPoint": {
    "x": 55.6,
    "y": 7.7,
    "headingDeg": 90
  },
  "lines": [
    {
      "id": "l-3",
      "color": "#4e79a7",
      "name": "to WALL_FLOWER_STAGING",
      "locked": false,
      "waitBeforeMs": 0,
      "waitAfterMs": 0,
      "waitBeforeName": "",
      "waitAfterName": "",
      "kind": "atomic",
      "endPoint": {
        "x": 23.1,
        "y": 47.2
      },
      "controlPoints": [],
      "heading": {
        "type": "linear",
        "startDeg": 90,
        "endDeg": 180
      }
    },
    {
      "id": "l-5",
      "color": "#4e79a7",
      "name": "WALL_FLOWER_STAGING park",
      "locked": false,
      "waitBeforeMs": 0,
      "waitAfterMs": 0,
      "waitBeforeName": "",
      "waitAfterName": "",
      "kind": "atomic",
      "endPoint": {
        "x": 14.5,
        "y": 92.5
      },
      "controlPoints": [
        {
          "x": 18,
          "y": 62
        },
        {
          "x": 14.5,
          "y": 74
        }
      ],
      "heading": {
        "type": "piecewise",
        "startDeg": 180,
        "endDeg": 270,
        "degrees": 0,
        "reverse": false,
        "piecewiseHeading": {
          "segments": [
            {
              "startProgress": 0,
              "endProgress": 0.4,
              "interpolationType": "linear",
              "reversed": false,
              "continueFromPrevious": false,
              "parameters": {
                "startDeg": 180,
                "endDeg": 270
              }
            },
            {
              "startProgress": 0.4,
              "endProgress": 1,
              "interpolationType": "constant",
              "reversed": false,
              "continueFromPrevious": false,
              "parameters": {
                "degrees": 270
              }
            }
          ]
        }
      }
    },
    {
      "id": "link-7",
      "name": "Link (never driven)",
      "color": "#6b7280",
      "kind": "atomic",
      "endPoint": {
        "x": 23.1,
        "y": 47.2
      },
      "controlPoints": [],
      "heading": {
        "type": "constant",
        "degrees": 180
      }
    },
    {
      "id": "l-8",
      "color": "#4e79a7",
      "name": "WALL_FLOWER to SCORING_FLOWER_STAGING",
      "locked": false,
      "waitBeforeMs": 0,
      "waitAfterMs": 0,
      "waitBeforeName": "",
      "waitAfterName": "",
      "kind": "atomic",
      "endPoint": {
        "x": 47.2,
        "y": 119.3
      },
      "controlPoints": [
        {
          "x": 26,
          "y": 70
        },
        {
          "x": 28,
          "y": 100
        }
      ],
      "heading": {
        "type": "piecewise",
        "startDeg": 180,
        "endDeg": 90,
        "degrees": 0,
        "reverse": false,
        "piecewiseHeading": {
          "segments": [
            {
              "startProgress": 0,
              "endProgress": 0.33,
              "interpolationType": "linear",
              "reversed": false,
              "continueFromPrevious": false,
              "parameters": {
                "startDeg": 180,
                "endDeg": 90
              }
            },
            {
              "startProgress": 0.33,
              "endProgress": 1,
              "interpolationType": "constant",
              "reversed": false,
              "continueFromPrevious": false,
              "parameters": {
                "degrees": 90
              }
            }
          ]
        }
      }
    },
    {
      "id": "l-10",
      "color": "#4e79a7",
      "name": "SCORING_FLOWER_STAGING park",
      "locked": false,
      "waitBeforeMs": 0,
      "waitAfterMs": 0,
      "waitBeforeName": "",
      "waitAfterName": "",
      "kind": "atomic",
      "endPoint": {
        "x": 14.5,
        "y": 92.5
      },
      "controlPoints": [
        {
          "x": 38,
          "y": 121
        },
        {
          "x": 32.5,
          "y": 106
        },
        {
          "x": 32.5,
          "y": 86
        },
        {
          "x": 32.5,
          "y": 76
        },
        {
          "x": 32.5,
          "y": 72
        },
        {
          "x": 14.5,
          "y": 70
        },
        {
          "x": 14.5,
          "y": 80
        }
      ],
      "heading": {
        "type": "piecewise",
        "startDeg": 90,
        "endDeg": -90,
        "degrees": 0,
        "reverse": false,
        "piecewiseHeading": {
          "segments": [
            {
              "startProgress": 0,
              "endProgress": 0.2,
              "interpolationType": "linear",
              "reversed": false,
              "continueFromPrevious": false,
              "parameters": {
                "startDeg": 90,
                "endDeg": -90
              }
            },
            {
              "startProgress": 0.2,
              "endProgress": 1,
              "interpolationType": "constant",
              "reversed": false,
              "continueFromPrevious": false,
              "parameters": {
                "degrees": 270
              }
            }
          ]
        }
      }
    },
    {
      "id": "link-12",
      "name": "Link (never driven)",
      "color": "#6b7280",
      "kind": "atomic",
      "endPoint": {
        "x": 47.2,
        "y": 119.3
      },
      "controlPoints": [],
      "heading": {
        "type": "constant",
        "degrees": 90
      }
    },
    {
      "id": "l-13",
      "color": "#4e79a7",
      "name": "SCORING_FLOWER_STAGING to SOLO_GARDEN_WALL (down the lane)",
      "locked": false,
      "waitBeforeMs": 0,
      "waitAfterMs": 0,
      "waitBeforeName": "",
      "waitAfterName": "",
      "kind": "atomic",
      "endPoint": {
        "x": 7.0,
        "y": 20.5
      },
      "controlPoints": [
        {
          "x": 32,
          "y": 112
        },
        {
          "x": 26,
          "y": 95
        },
        {
          "x": 26,
          "y": 60
        },
        {
          "x": 20,
          "y": 40
        },
        {
          "x": 10,
          "y": 34
        }
      ],
      "heading": {
        "type": "piecewise",
        "startDeg": 90,
        "endDeg": -90,
        "degrees": 0,
        "reverse": false,
        "piecewiseHeading": {
          "segments": [
            {
              "startProgress": 0,
              "endProgress": 0.8,
              "interpolationType": "linear",
              "reversed": false,
              "continueFromPrevious": false,
              "parameters": {
                "startDeg": 90,
                "endDeg": -90
              }
            },
            {
              "startProgress": 0.8,
              "endProgress": 1,
              "interpolationType": "constant",
              "reversed": false,
              "continueFromPrevious": false,
              "parameters": {
                "degrees": 270
              }
            }
          ]
        }
      }
    },
    {
      "id": "l-15",
      "color": "#4e79a7",
      "name": "SOLO_GARDEN_WALL park",
      "locked": false,
      "waitBeforeMs": 0,
      "waitAfterMs": 0,
      "waitBeforeName": "",
      "waitAfterName": "",
      "kind": "atomic",
      "endPoint": {
        "x": 14.5,
        "y": 92.5
      },
      "controlPoints": [
        {
          "x": 28,
          "y": 30
        },
        {
          "x": 30,
          "y": 45
        },
        {
          "x": 16,
          "y": 62
        },
        {
          "x": 14,
          "y": 72
        }
      ],
      "heading": {
        "type": "piecewise",
        "startDeg": 270,
        "endDeg": 270,
        "degrees": 0,
        "reverse": false,
        "piecewiseHeading": {
          "segments": [
            {
              "startProgress": 0,
              "endProgress": 0.3,
              "interpolationType": "linear",
              "reversed": false,
              "continueFromPrevious": false,
              "parameters": {
                "startDeg": 270,
                "endDeg": 270
              }
            },
            {
              "startProgress": 0.3,
              "endProgress": 1,
              "interpolationType": "constant",
              "reversed": false,
              "continueFromPrevious": false,
              "parameters": {
                "degrees": 270
              }
            }
          ]
        }
      }
    },
    {
      "id": "link-18",
      "name": "Link (never driven)",
      "color": "#6b7280",
      "kind": "atomic",
      "endPoint": {
        "x": 7.0,
        "y": 20.5
      },
      "controlPoints": [],
      "heading": {
        "type": "constant",
        "degrees": 270
      }
    },
    {
      "id": "l-19",
      "color": "#4e79a7",
      "name": "SOLO_GARDEN_WALL to GARDEN_LOOK (off the wall, round to face RIGHT)",
      "locked": false,
      "waitBeforeMs": 0,
      "waitAfterMs": 0,
      "waitBeforeName": "",
      "waitAfterName": "",
      "kind": "atomic",
      "endPoint": {
        "x": 14,
        "y": 19
      },
      "controlPoints": [
        {
          "x": 9,
          "y": 20
        }
      ],
      "heading": {
        "type": "piecewise",
        "startDeg": 270,
        "endDeg": 30,
        "degrees": 0,
        "reverse": false,
        "piecewiseHeading": {
          "segments": [
            {
              "startProgress": 0,
              "endProgress": 0.1,
              "interpolationType": "constant",
              "reversed": false,
              "continueFromPrevious": false,
              "parameters": {
                "degrees": 270
              }
            },
            {
              "startProgress": 0.1,
              "endProgress": 0.95,
              "interpolationType": "linear",
              "reversed": false,
              "continueFromPrevious": false,
              "parameters": {
                "startDeg": -90,
                "endDeg": 30
              }
            },
            {
              "startProgress": 0.95,
              "endProgress": 1,
              "interpolationType": "constant",
              "reversed": false,
              "continueFromPrevious": false,
              "parameters": {
                "degrees": 30
              }
            }
          ]
        }
      }
    },
    {
      "id": "l-21",
      "color": "#4e79a7",
      "name": "GARDEN_LOOK park",
      "locked": false,
      "waitBeforeMs": 0,
      "waitAfterMs": 0,
      "waitBeforeName": "",
      "waitAfterName": "",
      "kind": "atomic",
      "endPoint": {
        "x": 14.5,
        "y": 92.5
      },
      "controlPoints": [
        {
          "x": 30,
          "y": 40
        },
        {
          "x": 16,
          "y": 62
        },
        {
          "x": 14,
          "y": 72
        }
      ],
      "heading": {
        "type": "piecewise",
        "startDeg": 30,
        "endDeg": 270,
        "degrees": 0,
        "reverse": false,
        "piecewiseHeading": {
          "segments": [
            {
              "startProgress": 0,
              "endProgress": 0.3,
              "interpolationType": "constant",
              "reversed": false,
              "continueFromPrevious": false,
              "parameters": {
                "degrees": 30
              }
            },
            {
              "startProgress": 0.3,
              "endProgress": 0.9,
              "interpolationType": "linear",
              "reversed": false,
              "continueFromPrevious": false,
              "parameters": {
                "startDeg": 30,
                "endDeg": 270
              }
            },
            {
              "startProgress": 0.9,
              "endProgress": 1,
              "interpolationType": "constant",
              "reversed": false,
              "continueFromPrevious": false,
              "parameters": {
                "degrees": 270
              }
            }
          ]
        }
      }
    },
    {
      "id": "link-22",
      "name": "Link (never driven)",
      "color": "#6b7280",
      "kind": "atomic",
      "endPoint": {
        "x": 14,
        "y": 19
      },
      "controlPoints": [],
      "heading": {
        "type": "constant",
        "degrees": 30
      }
    },
    {
      "id": "l-23",
      "color": "#4e79a7",
      "name": "GARDEN_LOOK to NECTAR_RIGHT_CATCH (intake to the LOADING ZONE)",
      "locked": false,
      "waitBeforeMs": 0,
      "waitAfterMs": 0,
      "waitBeforeName": "",
      "waitAfterName": "",
      "kind": "atomic",
      "endPoint": {
        "x": 32.1,
        "y": 17
      },
      "controlPoints": [],
      "heading": {
        "type": "piecewise",
        "startDeg": 30,
        "endDeg": 109,
        "degrees": 0,
        "reverse": false,
        "piecewiseHeading": {
          "segments": [
            {
              "startProgress": 0,
              "endProgress": 0.9,
              "interpolationType": "linear",
              "reversed": false,
              "continueFromPrevious": false,
              "parameters": {
                "startDeg": 30,
                "endDeg": 109
              }
            },
            {
              "startProgress": 0.9,
              "endProgress": 1,
              "interpolationType": "constant",
              "reversed": false,
              "continueFromPrevious": false,
              "parameters": {
                "degrees": 109
              }
            }
          ]
        }
      }
    },
    {
      "id": "l-31",
      "color": "#4e79a7",
      "name": "NECTAR_RIGHT_CATCH to RIGHT_PARK_WALL",
      "locked": false,
      "waitBeforeMs": 0,
      "waitAfterMs": 0,
      "waitBeforeName": "",
      "waitAfterName": "",
      "kind": "atomic",
      "endPoint": {
        "x": 14.5,
        "y": 92.5
      },
      "controlPoints": [
        {
          "x": 30,
          "y": 40
        },
        {
          "x": 16,
          "y": 62
        },
        {
          "x": 14,
          "y": 72
        }
      ],
      "heading": {
        "type": "piecewise",
        "startDeg": 109,
        "endDeg": 270,
        "degrees": 0,
        "reverse": false,
        "piecewiseHeading": {
          "segments": [
            {
              "startProgress": 0,
              "endProgress": 0.3,
              "interpolationType": "constant",
              "reversed": false,
              "continueFromPrevious": false,
              "parameters": {
                "degrees": 109
              }
            },
            {
              "startProgress": 0.3,
              "endProgress": 0.9,
              "interpolationType": "linear",
              "reversed": false,
              "continueFromPrevious": false,
              "parameters": {
                "startDeg": 109,
                "endDeg": 270
              }
            },
            {
              "startProgress": 0.9,
              "endProgress": 1,
              "interpolationType": "constant",
              "reversed": false,
              "continueFromPrevious": false,
              "parameters": {
                "degrees": 270
              }
            }
          ]
        }
      }
    },
    {
      "id": "link-33",
      "name": "Link (never driven)",
      "color": "#6b7280",
      "kind": "atomic",
      "endPoint": {
        "x": 14,
        "y": 19
      },
      "controlPoints": [],
      "heading": {
        "type": "constant",
        "degrees": 30
      }
    },
    {
      "id": "l-34",
      "color": "#4e79a7",
      "name": "GARDEN_LOOK back to LEFT_AUTO_OFFSET (TIP 2 short)",
      "locked": false,
      "waitBeforeMs": 0,
      "waitAfterMs": 0,
      "waitBeforeName": "",
      "waitAfterName": "",
      "kind": "atomic",
      "endPoint": {
        "x": 40.7,
        "y": 121.1
      },
      "controlPoints": [
        {
          "x": 20,
          "y": 55
        },
        {
          "x": 28,
          "y": 98
        }
      ],
      "heading": {
        "type": "piecewise",
        "startDeg": 30,
        "endDeg": 298.7,
        "degrees": 0,
        "reverse": false,
        "piecewiseHeading": {
          "segments": [
            {
              "startProgress": 0,
              "endProgress": 0.1,
              "interpolationType": "constant",
              "reversed": false,
              "continueFromPrevious": false,
              "parameters": {
                "degrees": 30
              }
            },
            {
              "startProgress": 0.1,
              "endProgress": 0.8,
              "interpolationType": "linear",
              "reversed": false,
              "continueFromPrevious": false,
              "parameters": {
                "startDeg": 30,
                "endDeg": -61.3
              }
            },
            {
              "startProgress": 0.8,
              "endProgress": 1,
              "interpolationType": "constant",
              "reversed": false,
              "continueFromPrevious": false,
              "parameters": {
                "degrees": 298.7
              }
            }
          ]
        }
      }
    },
    {
      "id": "l-37",
      "color": "#4e79a7",
      "name": "LEFT_AUTO_OFFSET to RIGHT_PARK_WALL",
      "locked": false,
      "waitBeforeMs": 0,
      "waitAfterMs": 0,
      "waitBeforeName": "",
      "waitAfterName": "",
      "kind": "atomic",
      "endPoint": {
        "x": 14.5,
        "y": 92.5
      },
      "controlPoints": [
        {
          "x": 38,
          "y": 103
        },
        {
          "x": 27,
          "y": 91
        }
      ],
      "heading": {
        "type": "piecewise",
        "startDeg": 298.7,
        "endDeg": 270,
        "degrees": 0,
        "reverse": false,
        "piecewiseHeading": {
          "segments": [
            {
              "startProgress": 0,
              "endProgress": 0.7,
              "interpolationType": "linear",
              "reversed": false,
              "continueFromPrevious": false,
              "parameters": {
                "startDeg": 298.7,
                "endDeg": 270
              }
            },
            {
              "startProgress": 0.7,
              "endProgress": 1,
              "interpolationType": "constant",
              "reversed": false,
              "continueFromPrevious": false,
              "parameters": {
                "degrees": 270
              }
            }
          ]
        }
      }
    },
    {
      "id": "link-39",
      "name": "Link (never driven)",
      "color": "#6b7280",
      "kind": "atomic",
      "endPoint": {
        "x": 40.7,
        "y": 121.1
      },
      "controlPoints": [],
      "heading": {
        "type": "constant",
        "degrees": 298.7
      }
    },
    {
      "id": "l-40",
      "color": "#4e79a7",
      "name": "LEFT_AUTO_OFFSET to RIGHT_PARK_WALL",
      "locked": false,
      "waitBeforeMs": 0,
      "waitAfterMs": 0,
      "waitBeforeName": "",
      "waitAfterName": "",
      "kind": "atomic",
      "endPoint": {
        "x": 14.5,
        "y": 92.5
      },
      "controlPoints": [
        {
          "x": 38,
          "y": 103
        },
        {
          "x": 27,
          "y": 91
        }
      ],
      "heading": {
        "type": "piecewise",
        "startDeg": 298.7,
        "endDeg": 270,
        "degrees": 0,
        "reverse": false,
        "piecewiseHeading": {
          "segments": [
            {
              "startProgress": 0,
              "endProgress": 0.7,
              "interpolationType": "linear",
              "reversed": false,
              "continueFromPrevious": false,
              "parameters": {
                "startDeg": 298.7,
                "endDeg": 270
              }
            },
            {
              "startProgress": 0.7,
              "endProgress": 1,
              "interpolationType": "constant",
              "reversed": false,
              "continueFromPrevious": false,
              "parameters": {
                "degrees": 270
              }
            }
          ]
        }
      }
    },
    {
      "id": "link-44",
      "name": "Link (never driven)",
      "color": "#6b7280",
      "kind": "atomic",
      "endPoint": {
        "x": 47.2,
        "y": 119.3
      },
      "controlPoints": [],
      "heading": {
        "type": "constant",
        "degrees": 90
      }
    },
    {
      "id": "l-45",
      "color": "#4e79a7",
      "name": "SCORING_FLOWER_STAGING to RIGHT_PARK_WALL",
      "locked": false,
      "waitBeforeMs": 0,
      "waitAfterMs": 0,
      "waitBeforeName": "",
      "waitAfterName": "",
      "kind": "atomic",
      "endPoint": {
        "x": 14.5,
        "y": 92.5
      },
      "controlPoints": [
        {
          "x": 38,
          "y": 121
        },
        {
          "x": 32.5,
          "y": 106
        },
        {
          "x": 32.5,
          "y": 86
        },
        {
          "x": 32.5,
          "y": 76
        },
        {
          "x": 32.5,
          "y": 72
        },
        {
          "x": 14.5,
          "y": 70
        },
        {
          "x": 14.5,
          "y": 80
        }
      ],
      "heading": {
        "type": "piecewise",
        "startDeg": 90,
        "endDeg": -90,
        "degrees": 0,
        "reverse": false,
        "piecewiseHeading": {
          "segments": [
            {
              "startProgress": 0,
              "endProgress": 0.2,
              "interpolationType": "linear",
              "reversed": false,
              "continueFromPrevious": false,
              "parameters": {
                "startDeg": 90,
                "endDeg": -90
              }
            },
            {
              "startProgress": 0.2,
              "endProgress": 1,
              "interpolationType": "constant",
              "reversed": false,
              "continueFromPrevious": false,
              "parameters": {
                "degrees": 270
              }
            }
          ]
        }
      }
    }
  ],
  "shapes": [
    {
      "id": "biobuzz-red-hive",
      "name": "Red HIVE",
      "vertices": [
        {
          "x": 46,
          "y": 50
        },
        {
          "x": 48.6,
          "y": 50
        },
        {
          "x": 48.6,
          "y": 91.4
        },
        {
          "x": 46,
          "y": 91.4
        }
      ],
      "color": "#dc2626",
      "fillColor": "#ff6b6b"
    },
    {
      "id": "biobuzz-blue-hive",
      "name": "Blue HIVE",
      "vertices": [
        {
          "x": 96.5,
          "y": 91.4
        },
        {
          "x": 93.9,
          "y": 91.4
        },
        {
          "x": 93.9,
          "y": 50
        },
        {
          "x": 96.5,
          "y": 50
        }
      ],
      "color": "#2563eb",
      "fillColor": "#60a5fa"
    },
    {
      "id": "biobuzz-flower-top",
      "name": "Scoring-Side FLOWER",
      "vertices": [
        {
          "x": 43.4,
          "y": 141.5
        },
        {
          "x": 50.1,
          "y": 141.5
        },
        {
          "x": 50.1,
          "y": 139.4
        },
        {
          "x": 46.75,
          "y": 137.7
        },
        {
          "x": 43.4,
          "y": 139.4
        }
      ],
      "color": "#dc2626",
      "fillColor": "#ff6b6b"
    },
    {
      "id": "biobuzz-flower-right",
      "name": "Blue Alliance FLOWER",
      "vertices": [
        {
          "x": 141.5,
          "y": 98.1
        },
        {
          "x": 139.4,
          "y": 98.1
        },
        {
          "x": 137.7,
          "y": 94.75
        },
        {
          "x": 139.4,
          "y": 91.4
        },
        {
          "x": 141.5,
          "y": 91.4
        }
      ],
      "color": "#2563eb",
      "fillColor": "#60a5fa"
    },
    {
      "id": "biobuzz-flower-bottom",
      "name": "Audience-Side FLOWER",
      "vertices": [
        {
          "x": 91.15,
          "y": 0
        },
        {
          "x": 97.8,
          "y": 0
        },
        {
          "x": 97.8,
          "y": 2.1
        },
        {
          "x": 94.5,
          "y": 3.8
        },
        {
          "x": 91.15,
          "y": 2.1
        }
      ],
      "color": "#2563eb",
      "fillColor": "#60a5fa"
    },
    {
      "id": "biobuzz-flower-left",
      "name": "Red Alliance FLOWER",
      "vertices": [
        {
          "x": 0,
          "y": 50.35
        },
        {
          "x": 2.1,
          "y": 50.35
        },
        {
          "x": 3.8,
          "y": 47
        },
        {
          "x": 2.1,
          "y": 43.65
        },
        {
          "x": 0,
          "y": 43.65
        }
      ],
      "color": "#dc2626",
      "fillColor": "#ff6b6b"
    }
  ],
  "sequence": [
    {
      "kind": "path",
      "lineId": "l-3"
    },
    {
      "kind": "path",
      "lineId": "l-5"
    },
    {
      "kind": "path",
      "lineId": "link-7"
    },
    {
      "kind": "path",
      "lineId": "l-8"
    },
    {
      "kind": "path",
      "lineId": "l-10"
    },
    {
      "kind": "path",
      "lineId": "link-12"
    },
    {
      "kind": "path",
      "lineId": "l-13"
    },
    {
      "kind": "path",
      "lineId": "l-15"
    },
    {
      "kind": "path",
      "lineId": "link-18"
    },
    {
      "kind": "path",
      "lineId": "l-19"
    },
    {
      "kind": "path",
      "lineId": "l-21"
    },
    {
      "kind": "path",
      "lineId": "link-22"
    },
    {
      "kind": "path",
      "lineId": "l-23"
    },
    {
      "kind": "path",
      "lineId": "l-31"
    },
    {
      "kind": "path",
      "lineId": "link-33"
    },
    {
      "kind": "path",
      "lineId": "l-34"
    },
    {
      "kind": "path",
      "lineId": "l-37"
    },
    {
      "kind": "path",
      "lineId": "link-39"
    },
    {
      "kind": "path",
      "lineId": "l-40"
    },
    {
      "kind": "path",
      "lineId": "link-44"
    },
    {
      "kind": "path",
      "lineId": "l-45"
    }
  ],
  "fieldPoints": [],
  "robot": {
    "forwardVelocity": 75,
    "strafeVelocity": 65,
    "aVelocity": 3.141592653589793,
    "kFriction": 0.1,
    "rLength": 15.44,
    "rWidth": 16,
    "rForward": 0,
    "safetyMargin": 1,
    "maxVelocity": 50,
    "maxAcceleration": 50,
    "maxDeceleration": 50,
    "features": [
      {
        "name": "FLOWER poker",
        "length": 1.5,
        "width": 1.5,
        "forward": 8.5,
        "left": 0,
        "collides": true
      }
    ]
  },
  "activePaths": [],
  "auto": {
    "version": 1,
    "drawnFor": "RED",
    "registry": {
      "actions": [
        "LaunchAll",
        "PickFlower",
        "GardenGather",
        "LaunchOne",
        "SpinUp",
        "LaunchAllAimed",
        "LaunchOneAimed",
        "CatchNectar",
        "CallNectar",
        "PickFlowerLaunch"
      ],
      "conditions": [
        "Empty",
        "IntakeFull",
        "LeftCellUp",
        "RightCellUp",
        "Tip",
        "CameraBlind",
        "CellUp",
        "CellLastSeenUp",
        "Always",
        "NectarIn",
        "SuperPickAll"
      ],
      "events": [
        "Tip"
      ],
      "typicalS": {
        "LaunchAll": 2.5,
        "PickFlower": 4,
        "GardenGather": 3,
        "LaunchOne": 0.5,
        "SpinUp": 0.1,
        "LaunchAllAimed": 2.5,
        "LaunchOneAimed": 1.2,
        "CatchNectar": 0.6,
        "CallNectar": 0.1
      }
    },
    "points": {
      "RIGHT_START": [
        55.6,
        7.7,
        90
      ],
      "WALL_FLOWER_STAGING": [
        23.1,
        47.2,
        180
      ],
      "SCORING_FLOWER_STAGING": [
        47.2,
        119.3,
        90
      ],
      "RIGHT_PARK_WALL": [
        14.5,
        92.5,
        270
      ],
      "SOLO_GARDEN_WALL": [
        7.0,
        20.5,
        270
      ],
      "NECTAR_RIGHT_CATCH": [
        32.1,
        17,
        109
      ],
      "GARDEN_LOOK": [
        14,
        19,
        30
      ],
      "LEFT_AUTO_OFFSET": [
        40.7,
        121.1,
        298.7
      ]
    },
    "pathEnds": {
      "l-3": "WALL_FLOWER_STAGING",
      "l-5": "RIGHT_PARK_WALL",
      "l-8": "SCORING_FLOWER_STAGING",
      "l-10": "RIGHT_PARK_WALL",
      "l-13": "SOLO_GARDEN_WALL",
      "l-15": "RIGHT_PARK_WALL",
      "l-19": "GARDEN_LOOK",
      "l-21": "RIGHT_PARK_WALL",
      "l-23": "NECTAR_RIGHT_CATCH",
      "l-31": "RIGHT_PARK_WALL",
      "l-34": "LEFT_AUTO_OFFSET",
      "l-37": "RIGHT_PARK_WALL",
      "l-40": "RIGHT_PARK_WALL",
      "l-45": "RIGHT_PARK_WALL"
    },
    "cards": [
      {
        "id": "c-1",
        "kind": "action",
        "name": "SpinUp"
      },
      {
        "id": "c-2",
        "kind": "action",
        "name": "LaunchAllAimed"
      },
      {
        "id": "c-4",
        "kind": "path",
        "lineId": "l-3",
        "park": false
      },
      {
        "id": "c-6",
        "kind": "action",
        "name": "PickFlower",
        "timeoutS": 4.5
      },
      {
        "id": "c-9",
        "kind": "path",
        "lineId": "l-8",
        "park": false
      },
      {
        "id": "c-47",
        "kind": "firstOf",
        "label": "Super FLOWER pick, blind",
        "rows": [
          {
            "when": [
              "Always"
            ],
            "cards": [
              {
                "id": "c-11",
                "kind": "action",
                "name": "PickFlowerLaunch",
                "timeoutS": 8
              },
              {
                "id": "c-14",
                "kind": "path",
                "lineId": "l-13",
                "park": false
              },
              {
                "id": "c-16",
                "kind": "action",
                "name": "GardenGather",
                "timeoutS": 5.5
              },
              {
                "id": "c-17",
                "kind": "action",
                "name": "CallNectar"
              },
              {
                "id": "c-20",
                "kind": "path",
                "lineId": "l-19",
                "park": false
              },
              {
                "id": "c-43",
                "kind": "firstOf",
                "label": "RIGHT up? (TIP 2 in)",
                "rows": [
                  {
                    "when": [
                      "RightCellUp"
                    ],
                    "cards": [
                      {
                        "id": "c-24",
                        "kind": "path",
                        "lineId": "l-23",
                        "park": false
                      },
                      {
                        "id": "c-25",
                        "kind": "action",
                        "name": "LaunchAllAimed"
                      },
                      {
                        "id": "c-26",
                        "kind": "firstOf",
                        "label": "Hold for NECTAR 1, intake on",
                        "rows": [
                          {
                            "when": [
                              "NectarIn"
                            ],
                            "cards": []
                          },
                          {
                            "afterMs": 27200,
                            "matchClock": true,
                            "cards": []
                          }
                        ],
                        "alongside": "CatchNectar"
                      },
                      {
                        "id": "c-27",
                        "kind": "action",
                        "name": "LaunchAllAimed"
                      },
                      {
                        "id": "c-28",
                        "kind": "action",
                        "name": "CallNectar"
                      },
                      {
                        "id": "c-29",
                        "kind": "firstOf",
                        "label": "Hold for NECTAR 2, intake on",
                        "rows": [
                          {
                            "when": [
                              "NectarIn"
                            ],
                            "cards": []
                          },
                          {
                            "afterMs": 27400,
                            "matchClock": true,
                            "cards": []
                          }
                        ],
                        "alongside": "CatchNectar"
                      },
                      {
                        "id": "c-30",
                        "kind": "action",
                        "name": "LaunchAllAimed"
                      },
                      {
                        "id": "c-32",
                        "kind": "path",
                        "lineId": "l-31",
                        "park": true
                      }
                    ]
                  },
                  {
                    "afterMs": 400,
                    "cards": [
                      {
                        "id": "c-35",
                        "kind": "path",
                        "lineId": "l-34",
                        "park": false
                      },
                      {
                        "id": "c-42",
                        "kind": "firstOf",
                        "label": "LEFT still up?",
                        "rows": [
                          {
                            "when": [
                              "CellUp"
                            ],
                            "cards": [
                              {
                                "id": "c-36",
                                "kind": "action",
                                "name": "LaunchAllAimed"
                              },
                              {
                                "id": "c-38",
                                "kind": "path",
                                "lineId": "l-37",
                                "park": true
                              }
                            ]
                          },
                          {
                            "afterMs": 750,
                            "cards": [
                              {
                                "id": "c-41",
                                "kind": "path",
                                "lineId": "l-40",
                                "park": true
                              }
                            ]
                          }
                        ]
                      }
                    ]
                  }
                ]
              }
            ]
          },
          {
            "afterMs": 750,
            "cards": [
              {
                "id": "c-46",
                "kind": "path",
                "lineId": "l-45",
                "park": true
              }
            ]
          }
        ]
      }
    ],
    "startAt": "RIGHT_START",
    "linkPaths": [
      "link-7",
      "link-12",
      "link-18",
      "link-22",
      "link-33",
      "link-39",
      "link-44"
    ],
    "parkFrom": {
      "c-4": "l-5",
      "c-9": "l-10",
      "c-14": "l-15",
      "c-20": "l-21"
    },
    "teamSpots": [
      "LEFT_AUTO_OFFSET",
      "NECTAR_RIGHT_CATCH",
      "RIGHT_START",
      "SCORING_FLOWER_STAGING",
      "WALL_FLOWER_STAGING"
    ],
    "exportName": "R-Solo-3TIP-Check"
  }
}