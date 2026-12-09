{
  "version": "2.0.0",
  "timestamp": "2026-12-09T05:43:50.000Z",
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
        "type": "linear",
        "startDeg": 180,
        "endDeg": 90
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
      "id": "l-fl-to-leftcatch",
      "color": "#59a14f",
      "name": "SCORING_FLOWER_STAGING to NECTAR_LEFT_CATCH (turn the intake to the LOADING ZONE)",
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
      "controlPoints": [],
      "heading": {
        "type": "linear",
        "startDeg": 90,
        "endDeg": 215
      }
    },
    {
      "id": "l-lc-park-1",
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
      "id": "link-lc1",
      "name": "Link (never driven)",
      "color": "#6b7280",
      "kind": "atomic",
      "endPoint": {
        "x": 40.2,
        "y": 120.8
      },
      "controlPoints": [],
      "heading": {
        "type": "constant",
        "degrees": 215
      }
    },
    {
      "id": "l-aim-to-garden",
      "color": "#76b7b2",
      "name": "NECTAR_LEFT_CATCH to SOLO_GARDEN_WALL (along the wall lane)",
      "locked": false,
      "waitBeforeMs": 0,
      "waitAfterMs": 0,
      "waitBeforeName": "",
      "waitAfterName": "",
      "kind": "atomic",
      "endPoint": {
        "x": 10.5,
        "y": 18.0
      },
      "controlPoints": [
        {
          "x": 31,
          "y": 110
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
          "x": 24,
          "y": 38
        },
        {
          "x": 12,
          "y": 30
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
              "endProgress": 0.6,
              "interpolationType": "linear",
              "reversed": false,
              "continueFromPrevious": false,
              "parameters": {
                "startDeg": 215,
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
        "x": 10.5,
        "y": 18.0
      },
      "controlPoints": [],
      "heading": {
        "type": "constant",
        "degrees": 270
      }
    },
    {
      "id": "line-3tip-garden-to-catch",
      "color": "#4e79a7",
      "name": "GARDEN to NECTAR_RIGHT_CATCH",
      "locked": false,
      "waitBeforeMs": 0,
      "waitAfterMs": 0,
      "waitBeforeName": "",
      "waitAfterName": "",
      "kind": "atomic",
      "endPoint": {
        "x": 32.1,
        "y": 16.4
      },
      "controlPoints": [
        {
          "x": 22,
          "y": 18
        }
      ],
      "heading": {
        "type": "linear",
        "startDeg": 270,
        "endDeg": 85
      }
    },
    {
      "id": "line-3tip-right-catch-park",
      "color": "#b07aa1",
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
        "startDeg": 85,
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
                "startDeg": 85,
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
      "id": "link-3tip-2",
      "name": "Link (never driven)",
      "color": "#6b7280",
      "kind": "atomic",
      "endPoint": {
        "x": 32.1,
        "y": 16.4
      },
      "controlPoints": [],
      "heading": {
        "type": "constant",
        "degrees": 85
      }
    },
    {
      "id": "line-3tip-turn",
      "color": "#e15759",
      "name": "NECTAR_RIGHT_CATCH: turn the intake to the LOADING ZONE",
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
        "type": "linear",
        "startDeg": 85,
        "endDeg": 109
      }
    },
    {
      "id": "line-3tip-right-park",
      "color": "#b07aa1",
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
              "endProgress": 0.5,
              "interpolationType": "linear",
              "reversed": false,
              "continueFromPrevious": false,
              "parameters": {
                "startDeg": 109,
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
      "id": "link-3tip-3",
      "name": "Link (never driven)",
      "color": "#6b7280",
      "kind": "atomic",
      "endPoint": {
        "x": 32.1,
        "y": 16.4
      },
      "controlPoints": [],
      "heading": {
        "type": "constant",
        "degrees": 85
      }
    },
    {
      "id": "line-3tip-right-park-2",
      "color": "#b07aa1",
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
        "startDeg": 85,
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
                "startDeg": 85,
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
      "id": "link-3tip-4",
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
      "id": "line-3tip-right-park-3",
      "color": "#b07aa1",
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
              "endProgress": 0.5,
              "interpolationType": "linear",
              "reversed": false,
              "continueFromPrevious": false,
              "parameters": {
                "startDeg": 109,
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
      "id": "link-3tip-5",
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
      "id": "line-3tip-right-park-4",
      "color": "#b07aa1",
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
              "endProgress": 0.5,
              "interpolationType": "linear",
              "reversed": false,
              "continueFromPrevious": false,
              "parameters": {
                "startDeg": 109,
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
      "id": "link-lc2",
      "name": "Link (never driven)",
      "color": "#6b7280",
      "kind": "atomic",
      "endPoint": {
        "x": 40.2,
        "y": 120.8
      },
      "controlPoints": [],
      "heading": {
        "type": "constant",
        "degrees": 215
      }
    },
    {
      "id": "l-lc-to-garden-fb",
      "color": "#e15759",
      "name": "NECTAR_LEFT_CATCH to SOLO_GARDEN_WALL (along the wall lane)",
      "locked": false,
      "waitBeforeMs": 0,
      "waitAfterMs": 0,
      "waitBeforeName": "",
      "waitAfterName": "",
      "kind": "atomic",
      "endPoint": {
        "x": 10.5,
        "y": 18.0
      },
      "controlPoints": [
        {
          "x": 31,
          "y": 110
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
          "x": 24,
          "y": 38
        },
        {
          "x": 12,
          "y": 30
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
              "endProgress": 0.6,
              "interpolationType": "linear",
              "reversed": false,
              "continueFromPrevious": false,
              "parameters": {
                "startDeg": 215,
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
      "id": "l-fb-garden-park-1",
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
      "id": "link-fb1",
      "name": "Link (never driven)",
      "color": "#6b7280",
      "kind": "atomic",
      "endPoint": {
        "x": 10.5,
        "y": 18.0
      },
      "controlPoints": [],
      "heading": {
        "type": "constant",
        "degrees": 270
      }
    },
    {
      "id": "l-fb-garden-park-2",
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
        "NectarIn"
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
      "NECTAR_RIGHT_CATCH": [
        32.1,
        17,
        109
      ],
      "NECTAR_RIGHT_CATCH_APPROACH": [
        32.1,
        16.4,
        85
      ],
      "SOLO_GARDEN_WALL": [
        10.5,
        18.0,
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
      ]
    },
    "pathEnds": {
      "line-mw0be8id-zhk73u": "WALL_FLOWER_STAGING",
      "line-mw0cnl7i-qkksz9": "RIGHT_PARK_WALL",
      "line-3tip-garden-park": "RIGHT_PARK_WALL",
      "line-3tip-garden-to-catch": "NECTAR_RIGHT_CATCH_APPROACH",
      "line-3tip-right-catch-park": "RIGHT_PARK_WALL",
      "line-3tip-turn": "NECTAR_RIGHT_CATCH",
      "line-3tip-right-park": "RIGHT_PARK_WALL",
      "line-3tip-right-park-2": "RIGHT_PARK_WALL",
      "l-w2aim": "SCORING_FLOWER_STAGING",
      "l-aim-to-garden": "SOLO_GARDEN_WALL",
      "l-aim-to-right-hive": "RIGHT_AUTO_HIVE",
      "line-mw2h249b-qfhry3": "RIGHT_PARK_WALL",
      "line-mwdn0a01-rspfb": "RIGHT_PARK_WALL",
      "line-3tip-right-park-3": "RIGHT_PARK_WALL",
      "l-fl-park-1": "RIGHT_PARK_WALL",
      "line-3tip-right-park-4": "RIGHT_PARK_WALL",
      "l-fl-to-leftcatch": "NECTAR_LEFT_CATCH",
      "l-lc-park-1": "RIGHT_PARK_WALL",
      "l-lc-to-garden-fb": "SOLO_GARDEN_WALL",
      "l-fb-garden-park-1": "RIGHT_PARK_WALL",
      "l-fb-garden-park-2": "RIGHT_PARK_WALL"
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
                "id": "c-p-call",
                "kind": "action",
                "name": "CallNectar"
              },
              {
                "id": "c-p-turn",
                "kind": "path",
                "lineId": "l-fl-to-leftcatch",
                "park": false
              },
              {
                "id": "c-p-hold",
                "kind": "firstOf",
                "label": "A beat for the human player's NECTAR (TIP 2 short?): in, fire it at LEFT; none in 0.4 s, on to the 3 TIPs",
                "alongside": "CatchNectar",
                "rows": [
                  {
                    "afterMs": 400,
                    "cards": [
                      {
                        "id": "c-s-to-garden",
                        "kind": "path",
                        "lineId": "l-aim-to-garden",
                        "park": false
                      },
                      {
                        "id": "c-3tip-gather",
                        "kind": "action",
                        "name": "GardenGather",
                        "timeoutS": 5.5
                      },
                      {
                        "id": "c-3tip-to-catch",
                        "kind": "path",
                        "lineId": "line-3tip-garden-to-catch",
                        "park": false
                      },
                      {
                        "id": "c-3tip-right-up",
                        "kind": "firstOf",
                        "label": "RIGHT up? (TIP 2 in), facing the HIVE",
                        "rows": [
                          {
                            "when": [
                              "RightCellUp"
                            ],
                            "cards": [
                              {
                                "id": "c-3tip-turn",
                                "kind": "path",
                                "lineId": "line-3tip-turn",
                                "park": false
                              },
                              {
                                "id": "c-3tip-volley4",
                                "kind": "action",
                                "name": "LaunchAllAimed"
                              },
                              {
                                "id": "c-3tip-call",
                                "kind": "action",
                                "name": "CallNectar"
                              },
                              {
                                "id": "c-3tip-hold",
                                "kind": "firstOf",
                                "label": "Hold for the human player's NECTARs, intake on: until the first is in, at most 2.5 s",
                                "alongside": "CatchNectar",
                                "rows": [
                                  {
                                    "afterMs": 2500,
                                    "cards": [
                                      {
                                        "id": "c-3tip-park-4",
                                        "kind": "path",
                                        "lineId": "line-3tip-right-park-4",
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
                                        "id": "c-3tip-nectar-check",
                                        "kind": "firstOf",
                                        "label": "RIGHT still up? (fire both NECTARs at RIGHT)",
                                        "rows": [
                                          {
                                            "when": [
                                              "CellLastSeenUp"
                                            ],
                                            "cards": [
                                              {
                                                "id": "c-3tip-nectar-1",
                                                "kind": "action",
                                                "name": "LaunchOneAimed"
                                              },
                                              {
                                                "id": "c-3tip-nectar-2",
                                                "kind": "action",
                                                "name": "LaunchOneAimed"
                                              },
                                              {
                                                "id": "c-3tip-park",
                                                "kind": "path",
                                                "lineId": "line-3tip-right-park",
                                                "park": true
                                              }
                                            ]
                                          },
                                          {
                                            "afterMs": 750,
                                            "cards": [
                                              {
                                                "id": "c-3tip-park-3",
                                                "kind": "path",
                                                "lineId": "line-3tip-right-park-3",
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
                                "id": "c-3tip-park-2",
                                "kind": "path",
                                "lineId": "line-3tip-right-park-2",
                                "park": true
                              }
                            ]
                          }
                        ]
                      }
                    ]
                  },
                  {
                    "when": [
                      "NectarIn"
                    ],
                    "cards": [
                      {
                        "id": "c-p-nectar",
                        "kind": "action",
                        "name": "LaunchOneAimed"
                      },
                      {
                        "id": "c-p-to-garden",
                        "kind": "path",
                        "lineId": "l-lc-to-garden-fb",
                        "park": false
                      },
                      {
                        "id": "c-p-gather",
                        "kind": "action",
                        "name": "GardenGather",
                        "timeoutS": 5.5
                      },
                      {
                        "id": "c-p-park",
                        "kind": "path",
                        "lineId": "l-fb-garden-park-2",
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
      "link-lc1",
      "link-3tip-1",
      "link-3tip-2",
      "link-3tip-3",
      "link-3tip-4",
      "link-3tip-5",
      "link-lc2",
      "link-fb1"
    ],
    "parkFrom": {
      "c-mw0be8id-e596r": "line-mw0cnl7i-qkksz9",
      "c-s-w2aim": "l-fl-park-1",
      "c-s-to-garden": "line-3tip-garden-park",
      "c-3tip-to-catch": "line-3tip-right-catch-park",
      "c-p-turn": "l-lc-park-1",
      "c-p-to-garden": "l-fb-garden-park-1"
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
    "exportName": "R-Solo-3TIP"
  }
}