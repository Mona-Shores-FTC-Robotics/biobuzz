{
  "version": "2.0.0",
  "timestamp": "2026-12-09T07:29:12.000Z",
  "startPoint": {
    "x": 55.6,
    "y": 7.7,
    "locked": false,
    "headingDeg": 90
  },
  "lines": [
    {
      "id": "line-mw0be8id-zhk73u",
      "color": "#59a14f",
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
      "id": "line-mw0cnl7i-qkksz9",
      "color": "#f28e2b",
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
      "id": "link-1",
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
      "id": "l-w2aim",
      "color": "#b07aa1",
      "name": "WALL_FLOWER to SCORING_FLOWER_STAGING (nose first after the turn)",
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
      "id": "l-fl-park-1",
      "color": "#f28e2b",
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
      "id": "link-f1",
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
      "id": "l-aim-to-right-hive",
      "color": "#9c755f",
      "name": "SCORING_FLOWER_STAGING to RIGHT_AUTO_HIVE (TIP 1 late)",
      "locked": false,
      "waitBeforeMs": 0,
      "waitAfterMs": 0,
      "waitBeforeName": "",
      "waitAfterName": "",
      "kind": "atomic",
      "endPoint": {
        "x": 59.2,
        "y": 20.9
      },
      "controlPoints": [
        {
          "x": 60,
          "y": 114
        },
        {
          "x": 64,
          "y": 98
        },
        {
          "x": 64,
          "y": 72
        },
        {
          "x": 57,
          "y": 40
        }
      ],
      "heading": {
        "type": "piecewise",
        "startDeg": 90,
        "endDeg": 96.1,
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
              "endProgress": 0.8,
              "interpolationType": "constant",
              "reversed": false,
              "continueFromPrevious": false,
              "parameters": {
                "degrees": -90
              }
            },
            {
              "startProgress": 0.8,
              "endProgress": 1,
              "interpolationType": "linear",
              "reversed": false,
              "continueFromPrevious": false,
              "parameters": {
                "startDeg": -90,
                "endDeg": 96.1
              }
            }
          ]
        }
      }
    },
    {
      "id": "line-mw2h249b-qfhry3",
      "color": "#4e79a7",
      "name": "to RIGHT_PARK_WALL",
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
        "startDeg": 96.10000000000002,
        "endDeg": 270,
        "degrees": 0,
        "reverse": false,
        "piecewiseHeading": {
          "segments": [
            {
              "startProgress": 0,
              "endProgress": 0.5,
              "interpolationType": "linear",
              "reversed": false,
              "continueFromPrevious": false,
              "parameters": {
                "startDeg": 96.10000000000002,
                "endDeg": 270
              }
            },
            {
              "startProgress": 0.5,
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
      "id": "link-8",
      "name": "Link (never driven)",
      "color": "#6b7280",
      "kind": "atomic",
      "endPoint": {
        "x": 59.2,
        "y": 20.9
      },
      "controlPoints": [],
      "heading": {
        "type": "constant",
        "degrees": 96.10000000000002
      }
    },
    {
      "id": "line-mwdn0a01-rspfb",
      "color": "#4e79a7",
      "name": "to RIGHT_PARK_WALL",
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
        "startDeg": 96.10000000000002,
        "endDeg": 270,
        "degrees": 0,
        "reverse": false,
        "piecewiseHeading": {
          "segments": [
            {
              "startProgress": 0,
              "endProgress": 0.5,
              "interpolationType": "linear",
              "reversed": false,
              "continueFromPrevious": false,
              "parameters": {
                "startDeg": 96.10000000000002,
                "endDeg": 270
              }
            },
            {
              "startProgress": 0.5,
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
      "id": "link-f2",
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
      "id": "l-fl-to-zone",
      "color": "#59a14f",
      "name": "SCORING_FLOWER_STAGING through the LOADING ZONE to ZONE_EXIT",
      "locked": false,
      "waitBeforeMs": 0,
      "waitAfterMs": 0,
      "waitBeforeName": "",
      "waitAfterName": "",
      "kind": "atomic",
      "endPoint": {
        "x": 10.5,
        "y": 88.0
      },
      "controlPoints": [
        {
          "x": 30,
          "y": 122
        },
        {
          "x": 10.5,
          "y": 122
        },
        {
          "x": 10.5,
          "y": 104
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
              "endProgress": 0.6,
              "interpolationType": "linear",
              "reversed": false,
              "continueFromPrevious": false,
              "parameters": {
                "startDeg": 90,
                "endDeg": 270
              }
            },
            {
              "startProgress": 0.6,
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
      "id": "l-zone-park-1",
      "color": "#f28e2b",
      "name": "ZONE_EXIT park",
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
      "controlPoints": [],
      "heading": {
        "type": "constant",
        "degrees": 270
      }
    },
    {
      "id": "link-z1",
      "name": "Link (never driven)",
      "color": "#6b7280",
      "kind": "atomic",
      "endPoint": {
        "x": 10.5,
        "y": 88.0
      },
      "controlPoints": [],
      "heading": {
        "type": "constant",
        "degrees": 270
      }
    },
    {
      "id": "l-zone-to-garden",
      "color": "#76b7b2",
      "name": "ZONE_EXIT to SOLO_GARDEN_WALL (down the wall, round the WALL FLOWER)",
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
          "x": 18.5,
          "y": 66
        },
        {
          "x": 18.5,
          "y": 40
        }
      ],
      "heading": {
        "type": "constant",
        "degrees": 270
      }
    },
    {
      "id": "line-3tip-garden-park",
      "color": "#b07aa1",
      "name": "GARDEN_STAGING to RIGHT_PARK_WALL",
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
      "id": "link-3tip-1",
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
      "id": "l-small-sweep",
      "color": "#b07aa1",
      "name": "Small GARDEN sweep: SOLO_GARDEN_WALL down onto the audience wall and 4 in along it (intake at the wall)",
      "locked": false,
      "waitBeforeMs": 0,
      "waitAfterMs": 0,
      "waitBeforeName": "",
      "waitAfterName": "",
      "kind": "atomic",
      "endPoint": {
        "x": 12.5,
        "y": 9.8
      },
      "controlPoints": [
        {
          "x": 11.5,
          "y": 9.8
        },
        {
          "x": 11.5,
          "y": 9.8
        }
      ],
      "heading": {
        "type": "constant",
        "degrees": 270
      }
    },
    {
      "id": "l-g2wall",
      "color": "#4e79a7",
      "name": "GARDEN_SWEEP_END to WALL_SHOT: off the wall, turn the intake down the wall (0 deg), side on the wall",
      "locked": false,
      "waitBeforeMs": 0,
      "waitAfterMs": 0,
      "waitBeforeName": "",
      "waitAfterName": "",
      "kind": "atomic",
      "endPoint": {
        "x": 34.0,
        "y": 9.0
      },
      "controlPoints": [
        {
          "x": 16,
          "y": 17
        },
        {
          "x": 26,
          "y": 11
        }
      ],
      "heading": {
        "type": "piecewise",
        "startDeg": 270,
        "endDeg": 360,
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
              "endProgress": 0.7,
              "interpolationType": "linear",
              "reversed": false,
              "continueFromPrevious": false,
              "parameters": {
                "startDeg": 270,
                "endDeg": 360
              }
            },
            {
              "startProgress": 0.7,
              "endProgress": 1,
              "interpolationType": "constant",
              "reversed": false,
              "continueFromPrevious": false,
              "parameters": {
                "degrees": 360
              }
            }
          ]
        }
      }
    },
    {
      "id": "l-ws-park-1",
      "color": "#f28e2b",
      "name": "WALL_SHOT to RIGHT_PARK_WALL",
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
          "y": 25
        },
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
        "startDeg": 360,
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
                "startDeg": 360,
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
      "id": "link-w1",
      "name": "Link (never driven)",
      "color": "#6b7280",
      "kind": "atomic",
      "endPoint": {
        "x": 34.0,
        "y": 9.0
      },
      "controlPoints": [],
      "heading": {
        "type": "constant",
        "degrees": 0
      }
    },
    {
      "id": "l-wall-scoop",
      "color": "#59a14f",
      "name": "WALL_SHOT to WALL_SCOOP_END: along the audience wall, intake first",
      "locked": false,
      "waitBeforeMs": 0,
      "waitAfterMs": 0,
      "waitBeforeName": "",
      "waitAfterName": "",
      "kind": "atomic",
      "endPoint": {
        "x": 56.0,
        "y": 9.0
      },
      "controlPoints": [],
      "heading": {
        "type": "constant",
        "degrees": 0
      }
    },
    {
      "id": "l-we-park-1",
      "color": "#f28e2b",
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
          "x": 52,
          "y": 24
        },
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
        "startDeg": 360,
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
                "startDeg": 360,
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
      "id": "link-w2",
      "name": "Link (never driven)",
      "color": "#6b7280",
      "kind": "atomic",
      "endPoint": {
        "x": 56.0,
        "y": 9.0
      },
      "controlPoints": [],
      "heading": {
        "type": "constant",
        "degrees": 0
      }
    },
    {
      "id": "l-we-park-2",
      "color": "#f28e2b",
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
          "x": 52,
          "y": 24
        },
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
        "startDeg": 360,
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
                "startDeg": 360,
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
      "id": "link-w2b",
      "name": "Link (never driven)",
      "color": "#6b7280",
      "kind": "atomic",
      "endPoint": {
        "x": 56.0,
        "y": 9.0
      },
      "controlPoints": [],
      "heading": {
        "type": "constant",
        "degrees": 0
      }
    },
    {
      "id": "l-scoop-to-catch",
      "color": "#4e79a7",
      "name": "WALL_SCOOP_END to NECTAR_RIGHT_CATCH: off the wall, round to the left, the intake to the LOADING ZONE",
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
      "controlPoints": [
        {
          "x": 52,
          "y": 16
        },
        {
          "x": 42,
          "y": 18
        }
      ],
      "heading": {
        "type": "piecewise",
        "startDeg": 0,
        "endDeg": 109,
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
                "degrees": 0
              }
            },
            {
              "startProgress": 0.15,
              "endProgress": 0.8,
              "interpolationType": "linear",
              "reversed": false,
              "continueFromPrevious": false,
              "parameters": {
                "startDeg": 0,
                "endDeg": 109
              }
            },
            {
              "startProgress": 0.8,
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
      "id": "l-catch-park-1",
      "color": "#f28e2b",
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
              "interpolationType": "linear",
              "reversed": false,
              "continueFromPrevious": false,
              "parameters": {
                "startDeg": 109,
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
      "id": "link-c1",
      "name": "Link (never driven)",
      "color": "#6b7280",
      "kind": "atomic",
      "endPoint": {
        "x": 32.1,
        "y": 17
      },
      "controlPoints": [],
      "heading": {
        "type": "constant",
        "degrees": 109
      }
    },
    {
      "id": "l-catch-park-2",
      "color": "#f28e2b",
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
              "interpolationType": "linear",
              "reversed": false,
              "continueFromPrevious": false,
              "parameters": {
                "startDeg": 109,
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
      "id": "link-c2",
      "name": "Link (never driven)",
      "color": "#6b7280",
      "kind": "atomic",
      "endPoint": {
        "x": 32.1,
        "y": 17
      },
      "controlPoints": [],
      "heading": {
        "type": "constant",
        "degrees": 109
      }
    },
    {
      "id": "l-catch-park-3",
      "color": "#f28e2b",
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
              "interpolationType": "linear",
              "reversed": false,
              "continueFromPrevious": false,
              "parameters": {
                "startDeg": 109,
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
      "id": "link-w3",
      "name": "Link (never driven)",
      "color": "#6b7280",
      "kind": "atomic",
      "endPoint": {
        "x": 34.0,
        "y": 9.0
      },
      "controlPoints": [],
      "heading": {
        "type": "constant",
        "degrees": 0
      }
    },
    {
      "id": "l-ws-park-2",
      "color": "#f28e2b",
      "name": "WALL_SHOT to RIGHT_PARK_WALL",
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
          "y": 25
        },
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
        "startDeg": 360,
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
                "startDeg": 360,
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
      "id": "link-z2",
      "name": "Link (never driven)",
      "color": "#6b7280",
      "kind": "atomic",
      "endPoint": {
        "x": 10.5,
        "y": 88.0
      },
      "controlPoints": [],
      "heading": {
        "type": "constant",
        "degrees": 270
      }
    },
    {
      "id": "l-zone-to-leftcatch",
      "color": "#e15759",
      "name": "ZONE_EXIT back to NECTAR_LEFT_CATCH (NECTAR aboard)",
      "locked": false,
      "waitBeforeMs": 0,
      "waitAfterMs": 0,
      "waitBeforeName": "",
      "waitAfterName": "",
      "kind": "atomic",
      "endPoint": {
        "x": 40.2,
        "y": 120.8
      },
      "controlPoints": [
        {
          "x": 13,
          "y": 104
        },
        {
          "x": 26,
          "y": 118
        }
      ],
      "heading": {
        "type": "piecewise",
        "startDeg": 270,
        "endDeg": 215,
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
                "startDeg": 270,
                "endDeg": 215
              }
            },
            {
              "startProgress": 0.8,
              "endProgress": 1,
              "interpolationType": "constant",
              "reversed": false,
              "continueFromPrevious": false,
              "parameters": {
                "degrees": 215
              }
            }
          ]
        }
      }
    },
    {
      "id": "l-lc-park-2",
      "color": "#f28e2b",
      "name": "NECTAR_LEFT_CATCH park",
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
          "x": 36,
          "y": 116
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
        "startDeg": 215,
        "endDeg": 270,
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
                "startDeg": 215,
                "endDeg": 270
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
      "id": "link-f4",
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
      "id": "l-fl-to-garden",
      "color": "#76b7b2",
      "name": "SCORING_FLOWER_STAGING straight to SOLO_GARDEN_WALL (all eight counted: no LOADING ZONE)",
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
      "id": "l-direct-garden-park",
      "color": "#b07aa1",
      "name": "GARDEN_STAGING to RIGHT_PARK_WALL",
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
      "lineId": "line-mw0be8id-zhk73u"
    },
    {
      "kind": "path",
      "lineId": "line-mw0cnl7i-qkksz9"
    },
    {
      "kind": "path",
      "lineId": "link-1"
    },
    {
      "kind": "path",
      "lineId": "line-mw2z05td-jkwfz4"
    },
    {
      "kind": "path",
      "lineId": "line-mw2z05th-whpzzi"
    },
    {
      "kind": "path",
      "lineId": "link-2"
    },
    {
      "kind": "path",
      "lineId": "line-mw2h249a-6eklj4"
    },
    {
      "kind": "path",
      "lineId": "line-mw2h249i-g9eamy"
    },
    {
      "kind": "path",
      "lineId": "link-3"
    },
    {
      "kind": "path",
      "lineId": "line-rsolo-to-left-aimed"
    },
    {
      "kind": "path",
      "lineId": "line-rsolo-left-aimed-park-1"
    },
    {
      "kind": "path",
      "lineId": "link-4"
    },
    {
      "kind": "path",
      "lineId": "line-rsolo-left-aimed-park-2"
    },
    {
      "kind": "path",
      "lineId": "link-5"
    },
    {
      "kind": "path",
      "lineId": "line-mw2z8m8r-d4cyle"
    },
    {
      "kind": "path",
      "lineId": "line-mw2h249a-0a0w4q"
    },
    {
      "kind": "path",
      "lineId": "link-6"
    },
    {
      "kind": "path",
      "lineId": "line-mwdn0a01-rsp3c"
    },
    {
      "kind": "path",
      "lineId": "link-7"
    },
    {
      "kind": "path",
      "lineId": "line-mw2z1rrz-ltmk3y"
    },
    {
      "kind": "path",
      "lineId": "line-mw2h249b-qfhry3"
    },
    {
      "kind": "path",
      "lineId": "link-8"
    },
    {
      "kind": "path",
      "lineId": "line-mwdn0a01-rspfb"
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
      "GARDEN_STAGING": [
        11.5,
        22.1,
        270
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
      "RIGHT_AUTO_HIVE": [
        59.2,
        20.9,
        96.1
      ],
      "NECTAR_LEFT_CATCH": [
        40.2,
        120.8,
        215
      ],
      "ZONE_EXIT": [
        10.5,
        88.0,
        270
      ],
      "WALL_SHOT": [
        34.0,
        9.0,
        0
      ],
      "WALL_SCOOP_END": [
        56.0,
        9.0,
        0
      ],
      "SOLO_SWEEP_END": [
        12.5,
        9.8,
        270
      ],
      "NECTAR_RIGHT_CATCH": [
        32.1,
        17,
        109
      ]
    },
    "pathEnds": {
      "line-mw0be8id-zhk73u": "WALL_FLOWER_STAGING",
      "line-mw0cnl7i-qkksz9": "RIGHT_PARK_WALL",
      "line-3tip-garden-park": "RIGHT_PARK_WALL",
      "l-w2aim": "SCORING_FLOWER_STAGING",
      "l-aim-to-right-hive": "RIGHT_AUTO_HIVE",
      "line-mw2h249b-qfhry3": "RIGHT_PARK_WALL",
      "line-mwdn0a01-rspfb": "RIGHT_PARK_WALL",
      "l-fl-park-1": "RIGHT_PARK_WALL",
      "l-fl-to-zone": "ZONE_EXIT",
      "l-zone-park-1": "RIGHT_PARK_WALL",
      "l-zone-to-garden": "SOLO_GARDEN_WALL",
      "l-zone-to-leftcatch": "NECTAR_LEFT_CATCH",
      "l-lc-park-2": "RIGHT_PARK_WALL",
      "l-g2wall": "WALL_SHOT",
      "l-wall-scoop": "WALL_SCOOP_END",
      "l-ws-park-1": "RIGHT_PARK_WALL",
      "l-ws-park-2": "RIGHT_PARK_WALL",
      "l-we-park-1": "RIGHT_PARK_WALL",
      "l-we-park-2": "RIGHT_PARK_WALL",
      "l-small-sweep": "SOLO_SWEEP_END",
      "l-fl-to-garden": "SOLO_GARDEN_WALL",
      "l-direct-garden-park": "RIGHT_PARK_WALL",
      "l-scoop-to-catch": "NECTAR_RIGHT_CATCH",
      "l-catch-park-1": "RIGHT_PARK_WALL",
      "l-catch-park-2": "RIGHT_PARK_WALL",
      "l-catch-park-3": "RIGHT_PARK_WALL"
    },
    "cards": [
      {
        "id": "c-mw0be8ic-8rwew",
        "kind": "action",
        "name": "SpinUp"
      },
      {
        "id": "c-mw0be8ic-jdurq",
        "kind": "action",
        "name": "LaunchAllAimed"
      },
      {
        "id": "c-mw0be8id-e596r",
        "kind": "path",
        "lineId": "line-mw0be8id-zhk73u",
        "park": false
      },
      {
        "id": "c-mw0be8id-fud0d",
        "kind": "action",
        "name": "PickFlower",
        "timeoutS": 4.5
      },
      {
        "id": "c-s-w2aim",
        "kind": "path",
        "lineId": "l-w2aim",
        "park": false
      },
      {
        "id": "c-s-check-2",
        "kind": "firstOf",
        "label": "Super FLOWER pick, blind (Always): TIP 1 assumed in",
        "rows": [
          {
            "when": [
              "Always"
            ],
            "cards": [
              {
                "id": "c-super-pick",
                "kind": "action",
                "name": "PickFlowerLaunch",
                "timeoutS": 8
              },
              {
                "id": "c-a-all",
                "kind": "firstOf",
                "label": "All eight counted? Straight to the GARDEN; fewer, through the LOADING ZONE for the human player's NECTAR",
                "rows": [
                  {
                    "when": [
                      "SuperPickAll"
                    ],
                    "cards": [
                      {
                        "id": "c-d-to-garden",
                        "kind": "path",
                        "lineId": "l-fl-to-garden",
                        "park": false
                      },
                      {
                        "id": "c-3tip-gather-d",
                        "kind": "action",
                        "name": "GardenGather",
                        "timeoutS": 5.5
                      },
                      {
                        "id": "c-w-sweep-d",
                        "kind": "path",
                        "lineId": "l-small-sweep",
                        "park": false,
                        "through": true
                      },
                      {
                        "id": "c-w-to-shot-d",
                        "kind": "path",
                        "lineId": "l-g2wall",
                        "park": false
                      },
                      {
                        "id": "c-w-check-1-d",
                        "kind": "firstOf",
                        "label": "Volley 4 at RIGHT, no camera: no NECTAR came in at the LOADING ZONE, so TIP 2 is in and RIGHT is up",
                        "rows": [
                          {
                            "when": [
                              "Always"
                            ],
                            "cards": [
                              {
                                "id": "c-w-volley4-d",
                                "kind": "action",
                                "name": "LaunchAllAimed"
                              },
                              {
                                "id": "c-w-scoop-d",
                                "kind": "path",
                                "lineId": "l-wall-scoop",
                                "park": false
                              },
                              {
                                "id": "c-b-to-catch-d",
                                "kind": "path",
                                "lineId": "l-scoop-to-catch",
                                "park": false
                              },
                              {
                                "id": "c-b-check-2-d",
                                "kind": "firstOf",
                                "label": "What the sweep took (TIP 1's dump) at RIGHT, no camera; then the human player's NECTARs",
                                "rows": [
                                  {
                                    "when": [
                                      "Always"
                                    ],
                                    "cards": [
                                      {
                                        "id": "c-b-volley5-d",
                                        "kind": "action",
                                        "name": "LaunchAllAimed"
                                      },
                                      {
                                        "id": "c-b-call-d",
                                        "kind": "action",
                                        "name": "CallNectar"
                                      },
                                      {
                                        "id": "c-b-hold-d",
                                        "kind": "firstOf",
                                        "label": "Hold for the human player's NECTARs, intake on: until the first is in, at most 2.5 s",
                                        "alongside": "CatchNectar",
                                        "rows": [
                                          {
                                            "afterMs": 2500,
                                            "cards": [
                                              {
                                                "id": "c-b-park-2-d",
                                                "kind": "path",
                                                "lineId": "l-catch-park-2",
                                                "park": true
                                              }
                                            ]
                                          },
                                          {
                                            "when": [
                                              "NectarIn"
                                            ],
                                            "cards": [
                                              {
                                                "id": "c-b-nectars-d",
                                                "kind": "action",
                                                "name": "LaunchAllAimed"
                                              },
                                              {
                                                "id": "c-b-park-1-d",
                                                "kind": "path",
                                                "lineId": "l-catch-park-1",
                                                "park": true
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
                                        "id": "c-b-park-3-d",
                                        "kind": "path",
                                        "lineId": "l-catch-park-3",
                                        "park": true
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
                                "id": "c-w-park-3-d",
                                "kind": "path",
                                "lineId": "l-ws-park-2",
                                "park": true
                              }
                            ]
                          }
                        ]
                      }
                    ]
                  },
                  {
                    "afterMs": 50,
                    "cards": [
                      {
                        "id": "c-z-to-zone",
                        "kind": "path",
                        "lineId": "l-fl-to-zone",
                        "park": false
                      },
                      {
                        "id": "c-z-check",
                        "kind": "firstOf",
                        "label": "Picked up a NECTAR in the LOADING ZONE (TIP 2 short)? Back to LEFT with it; none in 0.2 s, on to the 3 TIPs",
                        "rows": [
                          {
                            "when": [
                              "NectarIn"
                            ],
                            "cards": [
                              {
                                "id": "c-z-back",
                                "kind": "path",
                                "lineId": "l-zone-to-leftcatch",
                                "park": false
                              },
                              {
                                "id": "c-z-nectar",
                                "kind": "action",
                                "name": "LaunchOneAimed"
                              },
                              {
                                "id": "c-z-park",
                                "kind": "path",
                                "lineId": "l-lc-park-2",
                                "park": true
                              }
                            ]
                          },
                          {
                            "afterMs": 200,
                            "cards": [
                              {
                                "id": "c-s-to-garden",
                                "kind": "path",
                                "lineId": "l-zone-to-garden",
                                "park": false
                              },
                              {
                                "id": "c-3tip-gather",
                                "kind": "action",
                                "name": "GardenGather",
                                "timeoutS": 5.5
                              },
                              {
                                "id": "c-w-sweep",
                                "kind": "path",
                                "lineId": "l-small-sweep",
                                "park": false,
                                "through": true
                              },
                              {
                                "id": "c-w-to-shot",
                                "kind": "path",
                                "lineId": "l-g2wall",
                                "park": false
                              },
                              {
                                "id": "c-w-check-1",
                                "kind": "firstOf",
                                "label": "Volley 4 at RIGHT, no camera: no NECTAR came in at the LOADING ZONE, so TIP 2 is in and RIGHT is up",
                                "rows": [
                                  {
                                    "when": [
                                      "Always"
                                    ],
                                    "cards": [
                                      {
                                        "id": "c-w-volley4",
                                        "kind": "action",
                                        "name": "LaunchAllAimed"
                                      },
                                      {
                                        "id": "c-w-scoop",
                                        "kind": "path",
                                        "lineId": "l-wall-scoop",
                                        "park": false
                                      },
                                      {
                                        "id": "c-b-to-catch",
                                        "kind": "path",
                                        "lineId": "l-scoop-to-catch",
                                        "park": false
                                      },
                                      {
                                        "id": "c-b-check-2",
                                        "kind": "firstOf",
                                        "label": "What the sweep took (TIP 1's dump) at RIGHT, no camera; then the human player's NECTARs",
                                        "rows": [
                                          {
                                            "when": [
                                              "Always"
                                            ],
                                            "cards": [
                                              {
                                                "id": "c-b-volley5",
                                                "kind": "action",
                                                "name": "LaunchAllAimed"
                                              },
                                              {
                                                "id": "c-b-call",
                                                "kind": "action",
                                                "name": "CallNectar"
                                              },
                                              {
                                                "id": "c-b-hold",
                                                "kind": "firstOf",
                                                "label": "Hold for the human player's NECTARs, intake on: until the first is in, at most 2.5 s",
                                                "alongside": "CatchNectar",
                                                "rows": [
                                                  {
                                                    "afterMs": 2500,
                                                    "cards": [
                                                      {
                                                        "id": "c-b-park-2",
                                                        "kind": "path",
                                                        "lineId": "l-catch-park-2",
                                                        "park": true
                                                      }
                                                    ]
                                                  },
                                                  {
                                                    "when": [
                                                      "NectarIn"
                                                    ],
                                                    "cards": [
                                                      {
                                                        "id": "c-b-nectars",
                                                        "kind": "action",
                                                        "name": "LaunchAllAimed"
                                                      },
                                                      {
                                                        "id": "c-b-park-1",
                                                        "kind": "path",
                                                        "lineId": "l-catch-park-1",
                                                        "park": true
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
                                                "id": "c-b-park-3",
                                                "kind": "path",
                                                "lineId": "l-catch-park-3",
                                                "park": true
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
                                        "id": "c-w-park-3",
                                        "kind": "path",
                                        "lineId": "l-ws-park-2",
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
          },
          {
            "afterMs": 750,
            "cards": [
              {
                "id": "c-s-fb-to-right",
                "kind": "path",
                "lineId": "l-aim-to-right-hive",
                "park": false
              },
              {
                "id": "c-mwdn0a01-rsfb1",
                "kind": "firstOf",
                "label": "RIGHT CELL still up?",
                "rows": [
                  {
                    "when": [
                      "CellUp"
                    ],
                    "cards": [
                      {
                        "id": "c-mw2h249b-xpbq7",
                        "kind": "action",
                        "name": "LaunchAll"
                      },
                      {
                        "id": "c-mw2h249b-tphk6",
                        "kind": "path",
                        "lineId": "line-mw2h249b-qfhry3",
                        "park": true
                      }
                    ]
                  },
                  {
                    "afterMs": 750,
                    "cards": [
                      {
                        "id": "c-mwdn0a01-rspfb",
                        "kind": "path",
                        "lineId": "line-mwdn0a01-rspfb",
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
    ],
    "startAt": "RIGHT_START",
    "linkPaths": [
      "link-1",
      "link-f1",
      "link-8",
      "link-f2",
      "link-z1",
      "link-3tip-1",
      "link-w1",
      "link-w2",
      "link-w2b",
      "link-c1",
      "link-c2",
      "link-w3",
      "link-z2",
      "link-f4"
    ],
    "parkFrom": {
      "c-mw0be8id-e596r": "line-mw0cnl7i-qkksz9",
      "c-s-w2aim": "l-fl-park-1",
      "c-s-to-garden": "line-3tip-garden-park",
      "c-z-to-zone": "l-zone-park-1",
      "c-w-to-shot": "l-ws-park-1",
      "c-d-to-garden": "l-direct-garden-park"
    },
    "teamSpots": [
      "GARDEN_STAGING",
      "NECTAR_LEFT_CATCH",
      "NECTAR_RIGHT_CATCH",
      "RIGHT_AUTO_HIVE",
      "RIGHT_START",
      "SCORING_FLOWER_STAGING",
      "WALL_FLOWER_STAGING"
    ],
    "exportName": "R-Solo-3TIP-Roll"
  }
}