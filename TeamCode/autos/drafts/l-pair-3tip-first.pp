{
  "version": "2.0.0",
  "timestamp": "2026-12-09T09:28:30.000Z",
  "startPoint": {
    "x": 62.3,
    "y": 133.8,
    "locked": false,
    "headingDeg": 270
  },
  "lines": [
    {
      "id": "line-mw0c4s2s-i6yeu6",
      "color": "#76b7b2",
      "name": "LEFT_START straight down, then to L_FIRST_OBSERVE: camera toward LEFT (clear of the SCORING FLOWER)",
      "locked": false,
      "waitBeforeMs": 0,
      "waitAfterMs": 0,
      "waitBeforeName": "",
      "waitAfterName": "",
      "kind": "atomic",
      "endPoint": {
        "x": 47.4,
        "y": 119.3
      },
      "controlPoints": [
        {
          "x": 62.3,
          "y": 117.8
        },
        {
          "x": 52,
          "y": 119.3
        }
      ],
      "heading": {
        "type": "piecewise",
        "startDeg": 270,
        "endDeg": 290,
        "degrees": 0,
        "reverse": false,
        "piecewiseHeading": {
          "segments": [
            {
              "startProgress": 0,
              "endProgress": 0.35,
              "interpolationType": "constant",
              "reversed": false,
              "continueFromPrevious": false,
              "parameters": {
                "degrees": 270
              }
            },
            {
              "startProgress": 0.35,
              "endProgress": 1,
              "interpolationType": "linear",
              "reversed": false,
              "continueFromPrevious": false,
              "parameters": {
                "startDeg": 270,
                "endDeg": 290
              }
            }
          ]
        }
      }
    },
    {
      "id": "lnc-observe-park",
      "color": "#59a14f",
      "name": "L_FIRST_OBSERVE to LEFT_PARK (nose first)",
      "locked": false,
      "waitBeforeMs": 0,
      "waitAfterMs": 0,
      "waitBeforeName": "",
      "waitAfterName": "",
      "kind": "atomic",
      "endPoint": {
        "x": 14.5,
        "y": 120
      },
      "controlPoints": [],
      "heading": {
        "type": "piecewise",
        "startDeg": 290,
        "endDeg": 185,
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
                "startDeg": 290,
                "endDeg": 185
              }
            },
            {
              "startProgress": 0.4,
              "endProgress": 1,
              "interpolationType": "constant",
              "reversed": false,
              "continueFromPrevious": false,
              "parameters": {
                "degrees": 185
              }
            }
          ]
        }
      }
    },
    {
      "color": "#b07aa1",
      "locked": false,
      "waitBeforeMs": 0,
      "waitAfterMs": 0,
      "waitBeforeName": "",
      "waitAfterName": "",
      "id": "link-o1",
      "name": "Link (never driven)",
      "kind": "atomic",
      "endPoint": {
        "x": 47.4,
        "y": 119.3
      },
      "controlPoints": [],
      "heading": {
        "type": "constant",
        "degrees": 290
      }
    },
    {
      "id": "lnc-observe-to-flower",
      "color": "#59a14f",
      "name": "Turn in place to the SCORING FLOWER at L_FIRST_OBSERVE",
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
      "controlPoints": [],
      "heading": {
        "type": "linear",
        "startDeg": 290,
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
      "color": "#b07aa1",
      "locked": false,
      "waitBeforeMs": 0,
      "waitAfterMs": 0,
      "waitBeforeName": "",
      "waitAfterName": "",
      "id": "l-scoring-to-wall",
      "name": "SCORING_FLOWER_STAGING to WALL_FLOWER_STAGING (down the outside lane, empty)",
      "kind": "atomic",
      "endPoint": {
        "x": 23.1,
        "y": 47.2
      },
      "controlPoints": [
        {
          "x": 28,
          "y": 100
        },
        {
          "x": 26,
          "y": 70
        }
      ],
      "heading": {
        "type": "piecewise",
        "startDeg": 90,
        "endDeg": 180,
        "degrees": 0,
        "reverse": false,
        "piecewiseHeading": {
          "segments": [
            {
              "startProgress": 0,
              "endProgress": 0.6,
              "interpolationType": "constant",
              "reversed": false,
              "continueFromPrevious": false,
              "parameters": {
                "degrees": 90
              }
            },
            {
              "startProgress": 0.6,
              "endProgress": 1,
              "interpolationType": "linear",
              "reversed": false,
              "continueFromPrevious": false,
              "parameters": {
                "startDeg": 90,
                "endDeg": 180
              }
            }
          ]
        }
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
      "color": "#b07aa1",
      "locked": false,
      "waitBeforeMs": 0,
      "waitAfterMs": 0,
      "waitBeforeName": "",
      "waitAfterName": "",
      "id": "l-wall-to-catch",
      "name": "WALL_FLOWER_STAGING to NECTAR_RIGHT_CATCH (the intake round to the LOADING ZONE)",
      "kind": "atomic",
      "endPoint": {
        "x": 32.1,
        "y": 17
      },
      "controlPoints": [
        {
          "x": 30,
          "y": 38
        }
      ],
      "heading": {
        "type": "linear",
        "startDeg": 180,
        "endDeg": 109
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
  "sequence": [],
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
      "LEFT_START": [
        62.3,
        133.8,
        270
      ],
      "L_FIRST_OBSERVE": [
        47.4,
        119.3,
        290
      ],
      "SCORING_FLOWER_STAGING": [
        47.2,
        119.3,
        90
      ],
      "WALL_FLOWER_STAGING": [
        23.1,
        47.2,
        180
      ],
      "NECTAR_RIGHT_CATCH": [
        32.1,
        17,
        109
      ],
      "RIGHT_PARK_WALL": [
        14.5,
        92.5,
        270
      ],
      "LEFT_PARK": [
        14.5,
        120,
        0
      ]
    },
    "pathEnds": {
      "line-mw0c4s2s-i6yeu6": "L_FIRST_OBSERVE",
      "lnc-observe-park": "LEFT_PARK",
      "lnc-observe-to-flower": "SCORING_FLOWER_STAGING",
      "l-fl-park-1": "RIGHT_PARK_WALL",
      "l-scoring-to-wall": "WALL_FLOWER_STAGING",
      "line-mw0cnl7i-qkksz9": "RIGHT_PARK_WALL",
      "l-wall-to-catch": "NECTAR_RIGHT_CATCH",
      "l-catch-park-1": "RIGHT_PARK_WALL",
      "l-catch-park-2": "RIGHT_PARK_WALL",
      "l-catch-park-3": "RIGHT_PARK_WALL"
    },
    "cards": [
      {
        "id": "c-spin",
        "kind": "action",
        "name": "SpinUp"
      },
      {
        "id": "c-to-observe",
        "kind": "path",
        "lineId": "line-mw0c4s2s-i6yeu6",
        "park": false
      },
      {
        "id": "c-wait-tip1",
        "kind": "firstOf",
        "label": "Wait for TIP 1 (the partner's preloads at RIGHT)",
        "alongside": "SpinUp",
        "rows": [
          {
            "when": [
              "CellUp"
            ],
            "cards": [
              {
                "id": "c-turn",
                "kind": "path",
                "lineId": "lnc-observe-to-flower",
                "park": false
              },
              {
                "id": "c-super-pick",
                "kind": "action",
                "name": "PickFlowerLaunch",
                "timeoutS": 8
              },
              {
                "id": "c-to-wall",
                "kind": "path",
                "lineId": "l-scoring-to-wall",
                "park": false
              },
              {
                "id": "c-wall-pick",
                "kind": "action",
                "name": "PickFlower",
                "timeoutS": 4.5
              },
              {
                "id": "c-to-catch",
                "kind": "path",
                "lineId": "l-wall-to-catch",
                "park": false
              },
              {
                "id": "c-b-check-2-d",
                "kind": "firstOf",
                "label": "WALL FLOWER's 4 at RIGHT, no camera; then the human player's two NECTARs (4 POLLEN + 2 NECTAR tips it)",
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
            "afterMs": 9000,
            "matchClock": true,
            "adjustable": true,
            "tip": 1,
            "cards": [
              {
                "id": "c-no-tip-park",
                "kind": "path",
                "lineId": "lnc-observe-park",
                "park": true
              }
            ]
          }
        ]
      }
    ],
    "startAt": "LEFT_START",
    "linkPaths": [
      "link-o1",
      "link-f1",
      "link-1",
      "link-c1",
      "link-c2"
    ],
    "parkFrom": {
      "c-to-observe": "lnc-observe-park",
      "c-turn": "l-fl-park-1",
      "c-to-wall": "line-mw0cnl7i-qkksz9"
    },
    "teamSpots": [
      "LEFT_PARK",
      "LEFT_START",
      "NECTAR_RIGHT_CATCH",
      "SCORING_FLOWER_STAGING",
      "WALL_FLOWER_STAGING"
    ],
    "exportName": "L-Pair-3TIP-First"
  }
}
