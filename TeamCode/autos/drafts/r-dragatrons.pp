{
  "version": "2.0.0",
  "timestamp": "2026-12-10T00:00:00.000Z",
  "startPoint": {
    "x": 55.6,
    "y": 7.7,
    "locked": false,
    "headingDeg": 90
  },
  "lines": [
    {
      "id": "l-garden",
      "color": "#4e79a7",
      "name": "RIGHT_START to SOLO_GARDEN_WALL (the GARDEN)",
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
          "x": 40,
          "y": 24
        },
        {
          "x": 20,
          "y": 24
        }
      ],
      "heading": {
        "type": "linear",
        "startDeg": 90,
        "endDeg": 270
      }
    },
    {
      "id": "l-up",
      "color": "#4e79a7",
      "name": "GARDEN up the outer lane to LEFT_AUTO_OFFSET",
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
          "x": 18,
          "y": 20
        },
        {
          "x": 30,
          "y": 34
        },
        {
          "x": 32,
          "y": 70
        },
        {
          "x": 30,
          "y": 100
        }
      ],
      "heading": {
        "type": "linear",
        "startDeg": 270,
        "endDeg": 298.7
      }
    },
    {
      "id": "l-park-left",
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
        "y": 118.0
      },
      "controlPoints": [
        {
          "x": 28,
          "y": 114
        }
      ],
      "heading": {
        "type": "linear",
        "startDeg": 298.7,
        "endDeg": 270
      }
    },
    {
      "id": "l-corner-in",
      "color": "#4e79a7",
      "name": "to DRAG_CORNER_IN: along the scoring-table wall, intake turned to the alliance wall",
      "locked": false,
      "waitBeforeMs": 0,
      "waitAfterMs": 0,
      "waitBeforeName": "",
      "waitAfterName": "",
      "kind": "atomic",
      "endPoint": {
        "x": 26.0,
        "y": 133.3
      },
      "controlPoints": [
        {
          "x": 34,
          "y": 128
        }
      ],
      "heading": {
        "type": "linear",
        "startDeg": 298.7,
        "endDeg": 180
      }
    },
    {
      "id": "l-corner",
      "color": "#4e79a7",
      "name": "DRAG_CORNER: straight in at the partner's 4 POLLEN against the alliance wall",
      "locked": false,
      "waitBeforeMs": 0,
      "waitAfterMs": 0,
      "waitBeforeName": "",
      "waitAfterName": "",
      "kind": "atomic",
      "endPoint": {
        "x": 12.0,
        "y": 133.3
      },
      "controlPoints": [],
      "heading": {
        "type": "constant",
        "degrees": 180
      }
    },
    {
      "id": "l-back",
      "color": "#4e79a7",
      "name": "DRAG_BACK_OUT: backs straight out, intake still to the alliance wall (no strafe)",
      "locked": false,
      "waitBeforeMs": 0,
      "waitAfterMs": 0,
      "waitBeforeName": "",
      "waitAfterName": "",
      "kind": "atomic",
      "endPoint": {
        "x": 34.0,
        "y": 126.5
      },
      "controlPoints": [],
      "heading": {
        "type": "linear",
        "startDeg": 180,
        "endDeg": 162
      }
    },
    {
      "id": "l-sflower",
      "color": "#4e79a7",
      "name": "turns into the SCORING FLOWER",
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
        "startDeg": 162,
        "endDeg": 90
      }
    },
    {
      "id": "l-park-sf",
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
        "y": 118.0
      },
      "controlPoints": [
        {
          "x": 30,
          "y": 112
        }
      ],
      "heading": {
        "type": "linear",
        "startDeg": 90,
        "endDeg": 270
      }
    },
    {
      "id": "l-wflower",
      "color": "#4e79a7",
      "name": "SCORING_FLOWER_STAGING down the outer lane to WALL_FLOWER_STAGING",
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
      "controlPoints": [
        {
          "x": 30,
          "y": 112
        },
        {
          "x": 31,
          "y": 90
        },
        {
          "x": 31,
          "y": 66
        }
      ],
      "heading": {
        "type": "piecewise",
        "piecewiseHeading": {
          "segments": [
            {
              "startProgress": 0,
              "endProgress": 0.8,
              "interpolationType": "constant",
              "parameters": {
                "degrees": 90
              }
            },
            {
              "startProgress": 0.8,
              "endProgress": 1,
              "interpolationType": "linear",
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
      "id": "l-park-wf",
      "color": "#4e79a7",
      "name": "WALL_FLOWER_STAGING to RIGHT_PARK_WALL",
      "locked": false,
      "waitBeforeMs": 0,
      "waitAfterMs": 0,
      "waitBeforeName": "",
      "waitAfterName": "",
      "kind": "atomic",
      "endPoint": {
        "x": 14.5,
        "y": 118.0
      },
      "controlPoints": [
        {
          "x": 35,
          "y": 60
        },
        {
          "x": 35,
          "y": 104
        },
        {
          "x": 30,
          "y": 114
        }
      ],
      "heading": {
        "type": "piecewise",
        "piecewiseHeading": {
          "segments": [
            {
              "startProgress": 0,
              "endProgress": 0.7,
              "interpolationType": "constant",
              "parameters": {
                "degrees": 180
              }
            },
            {
              "startProgress": 0.7,
              "endProgress": 1,
              "interpolationType": "linear",
              "parameters": {
                "startDeg": 180,
                "endDeg": 270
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
      "lineId": "l-garden"
    },
    {
      "kind": "path",
      "lineId": "l-up"
    },
    {
      "kind": "path",
      "lineId": "l-park-left"
    },
    {
      "kind": "path",
      "lineId": "l-corner-in"
    },
    {
      "kind": "path",
      "lineId": "l-corner"
    },
    {
      "kind": "path",
      "lineId": "l-back"
    },
    {
      "kind": "path",
      "lineId": "l-sflower"
    },
    {
      "kind": "path",
      "lineId": "l-park-sf"
    },
    {
      "kind": "path",
      "lineId": "l-wflower"
    },
    {
      "kind": "path",
      "lineId": "l-park-wf"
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
      "SOLO_GARDEN_WALL": [
        7.0,
        20.5,
        270
      ],
      "LEFT_AUTO_OFFSET": [
        40.7,
        121.1,
        298.7
      ],
      "DRAG_CORNER_IN": [
        26.0,
        133.3,
        180
      ],
      "DRAG_CORNER": [
        12.0,
        133.3,
        180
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
      "DRAG_PARK": [
        14.5,
        118.0,
        270
      ],
      "DRAG_BACK_OUT": [
        34.0,
        126.5,
        162
      ]
    },
    "pathEnds": {
      "l-garden": "SOLO_GARDEN_WALL",
      "l-up": "LEFT_AUTO_OFFSET",
      "l-park-left": "DRAG_PARK",
      "l-corner-in": "DRAG_CORNER_IN",
      "l-corner": "DRAG_CORNER",
      "l-sflower": "SCORING_FLOWER_STAGING",
      "l-park-sf": "DRAG_PARK",
      "l-wflower": "WALL_FLOWER_STAGING",
      "l-park-wf": "DRAG_PARK",
      "l-back": "DRAG_BACK_OUT"
    },
    "cards": [
      {
        "id": "c-a1",
        "kind": "action",
        "name": "SpinUp"
      },
      {
        "id": "c-a2",
        "kind": "action",
        "name": "LaunchAllAimed"
      },
      {
        "id": "c-l-garden",
        "kind": "path",
        "lineId": "l-garden",
        "park": false
      },
      {
        "id": "c-a3",
        "kind": "action",
        "name": "GardenGather",
        "timeoutS": 5.5
      },
      {
        "id": "c-l-up",
        "kind": "path",
        "lineId": "l-up",
        "park": false
      },
      {
        "id": "c-f-left",
        "kind": "firstOf",
        "label": "LEFT up? (TIP 1 in: the GARDEN load at LEFT)",
        "rows": [
          {
            "when": [
              "CellUp"
            ],
            "cards": [
              {
                "id": "c-a4",
                "kind": "action",
                "name": "LaunchAllAimed"
              },
              {
                "id": "c-l-corner-in",
                "kind": "path",
                "lineId": "l-corner-in",
                "park": false
              },
              {
                "id": "c-l-corner",
                "kind": "path",
                "lineId": "l-corner",
                "park": false
              },
              {
                "id": "c-f-corner",
                "kind": "firstOf",
                "label": "The partner's 4 POLLEN: intake on in the corner until full, at most 1.5 s",
                "rows": [
                  {
                    "when": [
                      "IntakeFull"
                    ],
                    "cards": []
                  },
                  {
                    "afterMs": 1500,
                    "cards": []
                  }
                ],
                "alongside": "CatchNectar"
              },
              {
                "id": "c-back",
                "kind": "path",
                "lineId": "l-back"
              },
              {
                "id": "c-l-sflower",
                "kind": "path",
                "lineId": "l-sflower",
                "park": false
              },
              {
                "id": "c-f-sf",
                "kind": "firstOf",
                "label": "LEFT still up? (last seen: the GARDEN volley)",
                "rows": [
                  {
                    "when": [
                      "CellLastSeenUp"
                    ],
                    "cards": [
                      {
                        "id": "c-a5",
                        "kind": "action",
                        "name": "PickFlowerLaunch",
                        "timeoutS": 8
                      },
                      {
                        "id": "c-l-wflower",
                        "kind": "path",
                        "lineId": "l-wflower",
                        "park": false
                      },
                      {
                        "id": "c-a6",
                        "kind": "action",
                        "name": "PickFlower",
                        "timeoutS": 4.5
                      },
                      {
                        "id": "c-f-right",
                        "kind": "firstOf",
                        "label": "RIGHT up? (TIP 2 in)",
                        "rows": [
                          {
                            "when": [
                              "RightCellUp"
                            ],
                            "cards": [
                              {
                                "id": "c-a7",
                                "kind": "action",
                                "name": "LaunchAllAimed"
                              },
                              {
                                "id": "c-l-park-wf",
                                "kind": "path",
                                "lineId": "l-park-wf",
                                "park": true
                              }
                            ]
                          },
                          {
                            "afterMs": 750,
                            "cards": [
                              {
                                "id": "c-l-park-wf",
                                "kind": "path",
                                "lineId": "l-park-wf",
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
                        "id": "c-l-park-sf",
                        "kind": "path",
                        "lineId": "l-park-sf",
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
                "id": "c-l-park-left",
                "kind": "path",
                "lineId": "l-park-left",
                "park": true
              }
            ]
          }
        ]
      }
    ],
    "startAt": "RIGHT_START",
    "teamSpots": [
      "LEFT_AUTO_OFFSET",
      "RIGHT_START",
      "SCORING_FLOWER_STAGING",
      "WALL_FLOWER_STAGING"
    ],
    "exportName": "R-Dragatrons"
  }
}