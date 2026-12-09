{
  "version": "2.0.0",
  "timestamp": "2026-12-09T20:13:06.000Z",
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
                "startDeg": 90,
                "endDeg": -90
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
      "id": "link-17",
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
      "id": "l-18",
      "color": "#4e79a7",
      "name": "SOLO_GARDEN_WALL to GARDEN_LOOK (off the wall, round to face RIGHT)",
      "locked": false,
      "waitBeforeMs": 0,
      "waitAfterMs": 0,
      "waitBeforeName": "",
      "waitAfterName": "",
      "kind": "atomic",
      "endPoint": {
        "x": 14.0,
        "y": 19.0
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
        "endDeg": 30.0,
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
                "endDeg": 30.0
              }
            },
            {
              "startProgress": 0.95,
              "endProgress": 1,
              "interpolationType": "constant",
              "reversed": false,
              "continueFromPrevious": false,
              "parameters": {
                "degrees": 30.0
              }
            }
          ]
        }
      }
    },
    {
      "id": "l-20",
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
        "startDeg": 30.0,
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
                "degrees": 30.0
              }
            },
            {
              "startProgress": 0.3,
              "endProgress": 0.9,
              "interpolationType": "linear",
              "reversed": false,
              "continueFromPrevious": false,
              "parameters": {
                "startDeg": 30.0,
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
      "id": "l-23",
      "color": "#4e79a7",
      "name": "SCORING_FLOWER_STAGING to LANE_CHECK (the intake turns past the LOADING ZONE: the human player rolls NECTAR 1 at it if the eight went in)",
      "locked": false,
      "waitBeforeMs": 0,
      "waitAfterMs": 0,
      "waitBeforeName": "",
      "waitAfterName": "",
      "kind": "atomic",
      "endPoint": {
        "x": 26.0,
        "y": 76.8
      },
      "controlPoints": [
        {
          "x": 40.8,
          "y": 116.2
        },
        {
          "x": 36.1,
          "y": 111.5
        },
        {
          "x": 32.7,
          "y": 104.4
        },
        {
          "x": 30.2,
          "y": 95.6
        },
        {
          "x": 28.1,
          "y": 86.2
        }
      ],
      "heading": {
        "type": "piecewise",
        "startDeg": 90,
        "endDeg": 270,
        "degrees": 0,
        "reverse": false,
        "piecewiseHeading": {
          "segments": [
            {
              "startProgress": 0,
              "endProgress": 0.4761904761904762,
              "interpolationType": "linear",
              "reversed": false,
              "continueFromPrevious": false,
              "parameters": {
                "startDeg": 90,
                "endDeg": 180
              }
            },
            {
              "startProgress": 0.4761904761904762,
              "endProgress": 0.9523809523809524,
              "interpolationType": "linear",
              "reversed": false,
              "continueFromPrevious": false,
              "parameters": {
                "startDeg": 180,
                "endDeg": 270
              }
            },
            {
              "startProgress": 0.9523809523809524,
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
      "id": "link-26",
      "name": "Link (never driven)",
      "color": "#6b7280",
      "kind": "atomic",
      "endPoint": {
        "x": 14.0,
        "y": 19.0
      },
      "controlPoints": [],
      "heading": {
        "type": "constant",
        "degrees": 30.0
      }
    },
    {
      "id": "l-27",
      "color": "#4e79a7",
      "name": "GARDEN_LOOK to WALL_ON: onto the audience wall, intake along it",
      "locked": false,
      "waitBeforeMs": 0,
      "waitAfterMs": 0,
      "waitBeforeName": "",
      "waitAfterName": "",
      "kind": "atomic",
      "endPoint": {
        "x": 20.0,
        "y": 8.6
      },
      "controlPoints": [],
      "heading": {
        "type": "piecewise",
        "startDeg": 30.0,
        "endDeg": 0.0,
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
                "startDeg": 30.0,
                "endDeg": 0.0
              }
            },
            {
              "startProgress": 0.7,
              "endProgress": 1,
              "interpolationType": "constant",
              "reversed": false,
              "continueFromPrevious": false,
              "parameters": {
                "degrees": 0.0
              }
            }
          ]
        }
      }
    },
    {
      "id": "l-29",
      "color": "#4e79a7",
      "name": "WALL_ON to WALL_SCOOP_END: the scoop along the audience wall, intake first",
      "locked": false,
      "waitBeforeMs": 0,
      "waitAfterMs": 0,
      "waitBeforeName": "",
      "waitAfterName": "",
      "kind": "atomic",
      "endPoint": {
        "x": 54.0,
        "y": 8.6
      },
      "controlPoints": [],
      "heading": {
        "type": "linear",
        "startDeg": 0.0,
        "endDeg": 0.0
      }
    },
    {
      "id": "l-32",
      "color": "#4e79a7",
      "name": "WALL_SCOOP_END to RIGHT_PARK_WALL",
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
          "x": 40,
          "y": 30
        },
        {
          "x": 18,
          "y": 60
        },
        {
          "x": 14,
          "y": 74
        }
      ],
      "heading": {
        "type": "piecewise",
        "startDeg": 0.0,
        "endDeg": 270,
        "degrees": 0,
        "reverse": false,
        "piecewiseHeading": {
          "segments": [
            {
              "startProgress": 0,
              "endProgress": 0.15,
              "interpolationType": "constant",
              "reversed": false,
              "continueFromPrevious": false,
              "parameters": {
                "degrees": 0.0
              }
            },
            {
              "startProgress": 0.15,
              "endProgress": 0.85,
              "interpolationType": "linear",
              "reversed": false,
              "continueFromPrevious": false,
              "parameters": {
                "startDeg": 0.0,
                "endDeg": -90
              }
            },
            {
              "startProgress": 0.85,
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
      "id": "link-35",
      "name": "Link (never driven)",
      "color": "#6b7280",
      "kind": "atomic",
      "endPoint": {
        "x": 14.0,
        "y": 19.0
      },
      "controlPoints": [],
      "heading": {
        "type": "constant",
        "degrees": 30.0
      }
    },
    {
      "id": "l-36",
      "color": "#4e79a7",
      "name": "GARDEN_LOOK to WALL_ON: onto the audience wall, intake along it",
      "locked": false,
      "waitBeforeMs": 0,
      "waitAfterMs": 0,
      "waitBeforeName": "",
      "waitAfterName": "",
      "kind": "atomic",
      "endPoint": {
        "x": 20.0,
        "y": 8.6
      },
      "controlPoints": [],
      "heading": {
        "type": "piecewise",
        "startDeg": 30.0,
        "endDeg": 0.0,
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
                "startDeg": 30.0,
                "endDeg": 0.0
              }
            },
            {
              "startProgress": 0.7,
              "endProgress": 1,
              "interpolationType": "constant",
              "reversed": false,
              "continueFromPrevious": false,
              "parameters": {
                "degrees": 0.0
              }
            }
          ]
        }
      }
    },
    {
      "id": "l-38",
      "color": "#4e79a7",
      "name": "WALL_ON to WALL_SCOOP_END: the scoop along the audience wall, intake first",
      "locked": false,
      "waitBeforeMs": 0,
      "waitAfterMs": 0,
      "waitBeforeName": "",
      "waitAfterName": "",
      "kind": "atomic",
      "endPoint": {
        "x": 54.0,
        "y": 8.6
      },
      "controlPoints": [],
      "heading": {
        "type": "linear",
        "startDeg": 0.0,
        "endDeg": 0.0
      }
    },
    {
      "id": "l-41",
      "color": "#4e79a7",
      "name": "WALL_SCOOP_END to RIGHT_PARK_WALL",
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
          "x": 40,
          "y": 30
        },
        {
          "x": 18,
          "y": 60
        },
        {
          "x": 14,
          "y": 74
        }
      ],
      "heading": {
        "type": "piecewise",
        "startDeg": 0.0,
        "endDeg": 270,
        "degrees": 0,
        "reverse": false,
        "piecewiseHeading": {
          "segments": [
            {
              "startProgress": 0,
              "endProgress": 0.15,
              "interpolationType": "constant",
              "reversed": false,
              "continueFromPrevious": false,
              "parameters": {
                "degrees": 0.0
              }
            },
            {
              "startProgress": 0.15,
              "endProgress": 0.85,
              "interpolationType": "linear",
              "reversed": false,
              "continueFromPrevious": false,
              "parameters": {
                "startDeg": 0.0,
                "endDeg": -90
              }
            },
            {
              "startProgress": 0.85,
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
      "id": "link-43",
      "name": "Link (never driven)",
      "color": "#6b7280",
      "kind": "atomic",
      "endPoint": {
        "x": 14.0,
        "y": 19.0
      },
      "controlPoints": [],
      "heading": {
        "type": "constant",
        "degrees": 30.0
      }
    },
    {
      "id": "l-44",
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
        "startDeg": 30.0,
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
                "degrees": 30.0
              }
            },
            {
              "startProgress": 0.1,
              "endProgress": 0.8,
              "interpolationType": "linear",
              "reversed": false,
              "continueFromPrevious": false,
              "parameters": {
                "startDeg": 30.0,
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
      "id": "l-47",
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
      "id": "link-49",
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
      "id": "l-50",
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
      "id": "link-55",
      "name": "Link (never driven)",
      "color": "#6b7280",
      "kind": "atomic",
      "endPoint": {
        "x": 14.0,
        "y": 19.0
      },
      "controlPoints": [],
      "heading": {
        "type": "constant",
        "degrees": 30.0
      }
    },
    {
      "id": "l-56",
      "color": "#4e79a7",
      "name": "GARDEN_LOOK back to LEFT_AUTO_OFFSET (no NECTAR, no camera: finish TIP 2)",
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
        "startDeg": 30.0,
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
                "degrees": 30.0
              }
            },
            {
              "startProgress": 0.1,
              "endProgress": 0.8,
              "interpolationType": "linear",
              "reversed": false,
              "continueFromPrevious": false,
              "parameters": {
                "startDeg": 30.0,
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
      "id": "l-59",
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
      "id": "link-62",
      "name": "Link (never driven)",
      "color": "#6b7280",
      "kind": "atomic",
      "endPoint": {
        "x": 14.0,
        "y": 19.0
      },
      "controlPoints": [],
      "heading": {
        "type": "constant",
        "degrees": 30.0
      }
    },
    {
      "id": "l-63",
      "color": "#4e79a7",
      "name": "GARDEN_LOOK to WALL_ON: onto the audience wall, intake along it",
      "locked": false,
      "waitBeforeMs": 0,
      "waitAfterMs": 0,
      "waitBeforeName": "",
      "waitAfterName": "",
      "kind": "atomic",
      "endPoint": {
        "x": 20.0,
        "y": 8.6
      },
      "controlPoints": [],
      "heading": {
        "type": "piecewise",
        "startDeg": 30.0,
        "endDeg": 0.0,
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
                "startDeg": 30.0,
                "endDeg": 0.0
              }
            },
            {
              "startProgress": 0.7,
              "endProgress": 1,
              "interpolationType": "constant",
              "reversed": false,
              "continueFromPrevious": false,
              "parameters": {
                "degrees": 0.0
              }
            }
          ]
        }
      }
    },
    {
      "id": "l-65",
      "color": "#4e79a7",
      "name": "WALL_ON to WALL_SCOOP_END: the scoop along the audience wall, intake first",
      "locked": false,
      "waitBeforeMs": 0,
      "waitAfterMs": 0,
      "waitBeforeName": "",
      "waitAfterName": "",
      "kind": "atomic",
      "endPoint": {
        "x": 54.0,
        "y": 8.6
      },
      "controlPoints": [],
      "heading": {
        "type": "linear",
        "startDeg": 0.0,
        "endDeg": 0.0
      }
    },
    {
      "id": "l-68",
      "color": "#4e79a7",
      "name": "WALL_SCOOP_END to RIGHT_PARK_WALL",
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
          "x": 40,
          "y": 30
        },
        {
          "x": 18,
          "y": 60
        },
        {
          "x": 14,
          "y": 74
        }
      ],
      "heading": {
        "type": "piecewise",
        "startDeg": 0.0,
        "endDeg": 270,
        "degrees": 0,
        "reverse": false,
        "piecewiseHeading": {
          "segments": [
            {
              "startProgress": 0,
              "endProgress": 0.15,
              "interpolationType": "constant",
              "reversed": false,
              "continueFromPrevious": false,
              "parameters": {
                "degrees": 0.0
              }
            },
            {
              "startProgress": 0.15,
              "endProgress": 0.85,
              "interpolationType": "linear",
              "reversed": false,
              "continueFromPrevious": false,
              "parameters": {
                "startDeg": 0.0,
                "endDeg": -90
              }
            },
            {
              "startProgress": 0.85,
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
      "id": "link-70",
      "name": "Link (never driven)",
      "color": "#6b7280",
      "kind": "atomic",
      "endPoint": {
        "x": 14.0,
        "y": 19.0
      },
      "controlPoints": [],
      "heading": {
        "type": "constant",
        "degrees": 30.0
      }
    },
    {
      "id": "l-71",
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
        "startDeg": 30.0,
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
                "degrees": 30.0
              }
            },
            {
              "startProgress": 0.1,
              "endProgress": 0.8,
              "interpolationType": "linear",
              "reversed": false,
              "continueFromPrevious": false,
              "parameters": {
                "startDeg": 30.0,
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
      "id": "l-74",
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
      "id": "link-76",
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
      "id": "l-77",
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
      "id": "link-83",
      "name": "Link (never driven)",
      "color": "#6b7280",
      "kind": "atomic",
      "endPoint": {
        "x": 14.0,
        "y": 19.0
      },
      "controlPoints": [],
      "heading": {
        "type": "constant",
        "degrees": 30.0
      }
    },
    {
      "id": "l-84",
      "color": "#4e79a7",
      "name": "GARDEN_LOOK to WALL_ON: onto the audience wall, intake along it",
      "locked": false,
      "waitBeforeMs": 0,
      "waitAfterMs": 0,
      "waitBeforeName": "",
      "waitAfterName": "",
      "kind": "atomic",
      "endPoint": {
        "x": 20.0,
        "y": 8.6
      },
      "controlPoints": [],
      "heading": {
        "type": "piecewise",
        "startDeg": 30.0,
        "endDeg": 0.0,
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
                "startDeg": 30.0,
                "endDeg": 0.0
              }
            },
            {
              "startProgress": 0.7,
              "endProgress": 1,
              "interpolationType": "constant",
              "reversed": false,
              "continueFromPrevious": false,
              "parameters": {
                "degrees": 0.0
              }
            }
          ]
        }
      }
    },
    {
      "id": "l-86",
      "color": "#4e79a7",
      "name": "WALL_ON to WALL_SCOOP_END: the scoop along the audience wall, intake first",
      "locked": false,
      "waitBeforeMs": 0,
      "waitAfterMs": 0,
      "waitBeforeName": "",
      "waitAfterName": "",
      "kind": "atomic",
      "endPoint": {
        "x": 54.0,
        "y": 8.6
      },
      "controlPoints": [],
      "heading": {
        "type": "linear",
        "startDeg": 0.0,
        "endDeg": 0.0
      }
    },
    {
      "id": "l-89",
      "color": "#4e79a7",
      "name": "WALL_SCOOP_END to RIGHT_PARK_WALL",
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
          "x": 40,
          "y": 30
        },
        {
          "x": 18,
          "y": 60
        },
        {
          "x": 14,
          "y": 74
        }
      ],
      "heading": {
        "type": "piecewise",
        "startDeg": 0.0,
        "endDeg": 270,
        "degrees": 0,
        "reverse": false,
        "piecewiseHeading": {
          "segments": [
            {
              "startProgress": 0,
              "endProgress": 0.15,
              "interpolationType": "constant",
              "reversed": false,
              "continueFromPrevious": false,
              "parameters": {
                "degrees": 0.0
              }
            },
            {
              "startProgress": 0.15,
              "endProgress": 0.85,
              "interpolationType": "linear",
              "reversed": false,
              "continueFromPrevious": false,
              "parameters": {
                "startDeg": 0.0,
                "endDeg": -90
              }
            },
            {
              "startProgress": 0.85,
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
      "id": "link-91",
      "name": "Link (never driven)",
      "color": "#6b7280",
      "kind": "atomic",
      "endPoint": {
        "x": 26.0,
        "y": 76.8
      },
      "controlPoints": [],
      "heading": {
        "type": "constant",
        "degrees": 270
      }
    },
    {
      "id": "l-92",
      "color": "#4e79a7",
      "name": "LANE_CHECK to SOLO_GARDEN_WALL",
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
          "x": 23.2,
          "y": 63.9
        },
        {
          "x": 20.5,
          "y": 51.1
        },
        {
          "x": 17.1,
          "y": 40.6
        },
        {
          "x": 12.8,
          "y": 33.6
        },
        {
          "x": 8.7,
          "y": 28.3
        }
      ],
      "heading": {
        "type": "linear",
        "startDeg": 270,
        "endDeg": 270
      }
    },
    {
      "id": "l-94",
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
      "id": "link-95",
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
      "id": "l-96",
      "color": "#4e79a7",
      "name": "SOLO_GARDEN_WALL to GARDEN_LOOK (off the wall, round to face RIGHT)",
      "locked": false,
      "waitBeforeMs": 0,
      "waitAfterMs": 0,
      "waitBeforeName": "",
      "waitAfterName": "",
      "kind": "atomic",
      "endPoint": {
        "x": 14.0,
        "y": 19.0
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
        "endDeg": 30.0,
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
                "endDeg": 30.0
              }
            },
            {
              "startProgress": 0.95,
              "endProgress": 1,
              "interpolationType": "constant",
              "reversed": false,
              "continueFromPrevious": false,
              "parameters": {
                "degrees": 30.0
              }
            }
          ]
        }
      }
    },
    {
      "id": "l-98",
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
        "startDeg": 30.0,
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
                "degrees": 30.0
              }
            },
            {
              "startProgress": 0.3,
              "endProgress": 0.9,
              "interpolationType": "linear",
              "reversed": false,
              "continueFromPrevious": false,
              "parameters": {
                "startDeg": 30.0,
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
      "id": "link-100",
      "name": "Link (never driven)",
      "color": "#6b7280",
      "kind": "atomic",
      "endPoint": {
        "x": 26.0,
        "y": 76.8
      },
      "controlPoints": [],
      "heading": {
        "type": "constant",
        "degrees": 270
      }
    },
    {
      "id": "l-101",
      "color": "#4e79a7",
      "name": "LANE_CHECK to SOLO_GARDEN_WALL",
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
          "x": 23.2,
          "y": 63.9
        },
        {
          "x": 20.5,
          "y": 51.1
        },
        {
          "x": 17.1,
          "y": 40.6
        },
        {
          "x": 12.8,
          "y": 33.6
        },
        {
          "x": 8.7,
          "y": 28.3
        }
      ],
      "heading": {
        "type": "linear",
        "startDeg": 270,
        "endDeg": 270
      }
    },
    {
      "id": "l-103",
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
      "id": "link-104",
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
      "id": "l-105",
      "color": "#4e79a7",
      "name": "SOLO_GARDEN_WALL to GARDEN_LOOK (off the wall, round to face RIGHT)",
      "locked": false,
      "waitBeforeMs": 0,
      "waitAfterMs": 0,
      "waitBeforeName": "",
      "waitAfterName": "",
      "kind": "atomic",
      "endPoint": {
        "x": 14.0,
        "y": 19.0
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
        "endDeg": 30.0,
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
                "endDeg": 30.0
              }
            },
            {
              "startProgress": 0.95,
              "endProgress": 1,
              "interpolationType": "constant",
              "reversed": false,
              "continueFromPrevious": false,
              "parameters": {
                "degrees": 30.0
              }
            }
          ]
        }
      }
    },
    {
      "id": "l-107",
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
        "startDeg": 30.0,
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
                "degrees": 30.0
              }
            },
            {
              "startProgress": 0.3,
              "endProgress": 0.9,
              "interpolationType": "linear",
              "reversed": false,
              "continueFromPrevious": false,
              "parameters": {
                "startDeg": 30.0,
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
      "id": "link-110",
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
      "id": "l-111",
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
      "lineId": "link-17"
    },
    {
      "kind": "path",
      "lineId": "l-18"
    },
    {
      "kind": "path",
      "lineId": "l-20"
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
      "lineId": "link-26"
    },
    {
      "kind": "path",
      "lineId": "l-27"
    },
    {
      "kind": "path",
      "lineId": "l-29"
    },
    {
      "kind": "path",
      "lineId": "l-32"
    },
    {
      "kind": "path",
      "lineId": "link-35"
    },
    {
      "kind": "path",
      "lineId": "l-36"
    },
    {
      "kind": "path",
      "lineId": "l-38"
    },
    {
      "kind": "path",
      "lineId": "l-41"
    },
    {
      "kind": "path",
      "lineId": "link-43"
    },
    {
      "kind": "path",
      "lineId": "l-44"
    },
    {
      "kind": "path",
      "lineId": "l-47"
    },
    {
      "kind": "path",
      "lineId": "link-49"
    },
    {
      "kind": "path",
      "lineId": "l-50"
    },
    {
      "kind": "path",
      "lineId": "link-55"
    },
    {
      "kind": "path",
      "lineId": "l-56"
    },
    {
      "kind": "path",
      "lineId": "l-59"
    },
    {
      "kind": "path",
      "lineId": "link-62"
    },
    {
      "kind": "path",
      "lineId": "l-63"
    },
    {
      "kind": "path",
      "lineId": "l-65"
    },
    {
      "kind": "path",
      "lineId": "l-68"
    },
    {
      "kind": "path",
      "lineId": "link-70"
    },
    {
      "kind": "path",
      "lineId": "l-71"
    },
    {
      "kind": "path",
      "lineId": "l-74"
    },
    {
      "kind": "path",
      "lineId": "link-76"
    },
    {
      "kind": "path",
      "lineId": "l-77"
    },
    {
      "kind": "path",
      "lineId": "link-83"
    },
    {
      "kind": "path",
      "lineId": "l-84"
    },
    {
      "kind": "path",
      "lineId": "l-86"
    },
    {
      "kind": "path",
      "lineId": "l-89"
    },
    {
      "kind": "path",
      "lineId": "link-91"
    },
    {
      "kind": "path",
      "lineId": "l-92"
    },
    {
      "kind": "path",
      "lineId": "l-94"
    },
    {
      "kind": "path",
      "lineId": "link-95"
    },
    {
      "kind": "path",
      "lineId": "l-96"
    },
    {
      "kind": "path",
      "lineId": "l-98"
    },
    {
      "kind": "path",
      "lineId": "link-100"
    },
    {
      "kind": "path",
      "lineId": "l-101"
    },
    {
      "kind": "path",
      "lineId": "l-103"
    },
    {
      "kind": "path",
      "lineId": "link-104"
    },
    {
      "kind": "path",
      "lineId": "l-105"
    },
    {
      "kind": "path",
      "lineId": "l-107"
    },
    {
      "kind": "path",
      "lineId": "link-110"
    },
    {
      "kind": "path",
      "lineId": "l-111"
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
      "GARDEN_LOOK": [
        14.0,
        19.0,
        30.0
      ],
      "WALL_ON": [
        20.0,
        8.6,
        0.0
      ],
      "WALL_SCOOP_END": [
        54.0,
        8.6,
        0.0
      ],
      "LEFT_AUTO_OFFSET": [
        40.7,
        121.1,
        298.7
      ],
      "LANE_CHECK": [
        26.0,
        76.8,
        270
      ]
    },
    "pathEnds": {
      "l-3": "WALL_FLOWER_STAGING",
      "l-5": "RIGHT_PARK_WALL",
      "l-8": "SCORING_FLOWER_STAGING",
      "l-10": "RIGHT_PARK_WALL",
      "l-13": "SOLO_GARDEN_WALL",
      "l-15": "RIGHT_PARK_WALL",
      "l-18": "GARDEN_LOOK",
      "l-20": "RIGHT_PARK_WALL",
      "l-23": "LANE_CHECK",
      "l-27": "WALL_ON",
      "l-29": "WALL_SCOOP_END",
      "l-32": "RIGHT_PARK_WALL",
      "l-36": "WALL_ON",
      "l-38": "WALL_SCOOP_END",
      "l-41": "RIGHT_PARK_WALL",
      "l-44": "LEFT_AUTO_OFFSET",
      "l-47": "RIGHT_PARK_WALL",
      "l-50": "RIGHT_PARK_WALL",
      "l-56": "LEFT_AUTO_OFFSET",
      "l-59": "RIGHT_PARK_WALL",
      "l-63": "WALL_ON",
      "l-65": "WALL_SCOOP_END",
      "l-68": "RIGHT_PARK_WALL",
      "l-71": "LEFT_AUTO_OFFSET",
      "l-74": "RIGHT_PARK_WALL",
      "l-77": "RIGHT_PARK_WALL",
      "l-84": "WALL_ON",
      "l-86": "WALL_SCOOP_END",
      "l-89": "RIGHT_PARK_WALL",
      "l-92": "SOLO_GARDEN_WALL",
      "l-94": "RIGHT_PARK_WALL",
      "l-96": "GARDEN_LOOK",
      "l-98": "RIGHT_PARK_WALL",
      "l-101": "SOLO_GARDEN_WALL",
      "l-103": "RIGHT_PARK_WALL",
      "l-105": "GARDEN_LOOK",
      "l-107": "RIGHT_PARK_WALL",
      "l-111": "RIGHT_PARK_WALL"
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
        "id": "c-113",
        "kind": "firstOf",
        "label": "Super FLOWER pick, blind",
        "rows": [
          {
            "when": [
              "Always"
            ],
            "cards": [
              {
                "id": "c-21",
                "kind": "action",
                "name": "PickFlowerLaunch",
                "timeoutS": 8
              },
              {
                "id": "c-24",
                "kind": "path",
                "lineId": "l-23",
                "park": false
              },
              {
                "id": "c-109",
                "kind": "firstOf",
                "label": "NECTAR aboard? (the human player counted the eight in and rolled it: TIP 2 made)",
                "rows": [
                  {
                    "when": [
                      "NectarIn"
                    ],
                    "cards": [
                      {
                        "id": "c-93",
                        "kind": "path",
                        "lineId": "l-92",
                        "park": false
                      },
                      {
                        "id": "c-99",
                        "kind": "action",
                        "name": "GardenGather",
                        "timeoutS": 5.5
                      },
                      {
                        "id": "c-97",
                        "kind": "path",
                        "lineId": "l-96",
                        "park": false
                      },
                      {
                        "id": "c-82",
                        "kind": "action",
                        "name": "LaunchAllAimed"
                      },
                      {
                        "id": "c-85",
                        "kind": "path",
                        "lineId": "l-84",
                        "park": false
                      },
                      {
                        "id": "c-87",
                        "kind": "path",
                        "lineId": "l-86",
                        "park": false
                      },
                      {
                        "id": "c-88",
                        "kind": "action",
                        "name": "LaunchAllAimed"
                      },
                      {
                        "id": "c-90",
                        "kind": "path",
                        "lineId": "l-89",
                        "park": true
                      }
                    ]
                  },
                  {
                    "afterMs": 20,
                    "cards": [
                      {
                        "id": "c-102",
                        "kind": "path",
                        "lineId": "l-101",
                        "park": false
                      },
                      {
                        "id": "c-108",
                        "kind": "action",
                        "name": "GardenGather",
                        "timeoutS": 5.5
                      },
                      {
                        "id": "c-106",
                        "kind": "path",
                        "lineId": "l-105",
                        "park": false
                      },
                      {
                        "id": "c-81",
                        "kind": "firstOf",
                        "label": "No camera? (no NECTAR came and no look: back to LEFT and fire, no CELL check)",
                        "rows": [
                          {
                            "when": [
                              "CameraBlind"
                            ],
                            "cards": [
                              {
                                "id": "c-57",
                                "kind": "path",
                                "lineId": "l-56",
                                "park": false
                              },
                              {
                                "id": "c-58",
                                "kind": "action",
                                "name": "LaunchAllAimed"
                              },
                              {
                                "id": "c-60",
                                "kind": "path",
                                "lineId": "l-59",
                                "park": true
                              }
                            ]
                          },
                          {
                            "afterMs": 20,
                            "cards": [
                              {
                                "id": "c-80",
                                "kind": "firstOf",
                                "label": "RIGHT up? (TIP 2 in)",
                                "rows": [
                                  {
                                    "when": [
                                      "RightCellUp"
                                    ],
                                    "cards": [
                                      {
                                        "id": "c-61",
                                        "kind": "action",
                                        "name": "LaunchAllAimed"
                                      },
                                      {
                                        "id": "c-64",
                                        "kind": "path",
                                        "lineId": "l-63",
                                        "park": false
                                      },
                                      {
                                        "id": "c-66",
                                        "kind": "path",
                                        "lineId": "l-65",
                                        "park": false
                                      },
                                      {
                                        "id": "c-67",
                                        "kind": "action",
                                        "name": "LaunchAllAimed"
                                      },
                                      {
                                        "id": "c-69",
                                        "kind": "path",
                                        "lineId": "l-68",
                                        "park": true
                                      }
                                    ]
                                  },
                                  {
                                    "afterMs": 400,
                                    "cards": [
                                      {
                                        "id": "c-72",
                                        "kind": "path",
                                        "lineId": "l-71",
                                        "park": false
                                      },
                                      {
                                        "id": "c-79",
                                        "kind": "firstOf",
                                        "label": "LEFT still up?",
                                        "rows": [
                                          {
                                            "when": [
                                              "CellUp"
                                            ],
                                            "cards": [
                                              {
                                                "id": "c-73",
                                                "kind": "action",
                                                "name": "LaunchAllAimed"
                                              },
                                              {
                                                "id": "c-75",
                                                "kind": "path",
                                                "lineId": "l-74",
                                                "park": true
                                              }
                                            ]
                                          },
                                          {
                                            "afterMs": 750,
                                            "cards": [
                                              {
                                                "id": "c-78",
                                                "kind": "path",
                                                "lineId": "l-77",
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
                "id": "c-112",
                "kind": "path",
                "lineId": "l-111",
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
      "link-17",
      "link-22",
      "link-26",
      "link-35",
      "link-43",
      "link-49",
      "link-55",
      "link-62",
      "link-70",
      "link-76",
      "link-83",
      "link-91",
      "link-95",
      "link-100",
      "link-104",
      "link-110"
    ],
    "parkFrom": {
      "c-4": "l-5",
      "c-9": "l-10",
      "c-14": "l-15",
      "c-19": "l-20",
      "c-93": "l-94",
      "c-97": "l-98",
      "c-102": "l-103",
      "c-106": "l-107"
    },
    "teamSpots": [
      "LEFT_AUTO_OFFSET",
      "RIGHT_START",
      "SCORING_FLOWER_STAGING",
      "WALL_FLOWER_STAGING"
    ],
    "exportName": "R-Solo-3TIP-Scoop"
  }
}