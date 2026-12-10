{
  "version": "2.0.0",
  "timestamp": "2026-12-08T22:21:48.645Z",
  "startPoint": {
    "x": 62.3,
    "y": 133.8,
    "locked": false,
    "headingDeg": 270
  },
  "lines": [
    {
      "kind": "atomic",
      "id": "ls-pre",
      "endPoint": {
        "x": 30.0,
        "y": 128.0
      },
      "controlPoints": [],
      "heading": {
        "type": "constant",
        "degrees": 270
      },
      "color": "#4e79a7",
      "locked": false,
      "waitBeforeMs": 0,
      "waitAfterMs": 0,
      "waitBeforeName": "",
      "waitAfterName": "",
      "name": "LEFT_START west to L_SPILL_LAUNCH (clear of the partner's LEFT_AUTO_HIVE)"
    },
    {
      "kind": "atomic",
      "id": "ls-down",
      "endPoint": {
        "x": 20.0,
        "y": 10.0
      },
      "controlPoints": [
        {
          "x": 19,
          "y": 116
        },
        {
          "x": 17,
          "y": 90
        },
        {
          "x": 17,
          "y": 50
        },
        {
          "x": 17,
          "y": 24
        }
      ],
      "heading": {
        "type": "piecewise",
        "piecewiseHeading": {
          "segments": [
            {
              "startProgress": 0,
              "endProgress": 0.82,
              "interpolationType": "constant",
              "parameters": {
                "degrees": 270
              }
            },
            {
              "startProgress": 0.82,
              "endProgress": 1,
              "interpolationType": "linear",
              "parameters": {
                "startDeg": 270,
                "endDeg": 360
              }
            }
          ]
        }
      },
      "color": "#4e79a7",
      "locked": false,
      "waitBeforeMs": 0,
      "waitAfterMs": 0,
      "waitBeforeName": "",
      "waitAfterName": "",
      "name": "L_SPILL_LAUNCH down the alliance-wall side to L_SPILL_WALL_ON (intake first through TIP 1's spill)"
    },
    {
      "kind": "atomic",
      "id": "ls-sweep",
      "endPoint": {
        "x": 54.0,
        "y": 10.0
      },
      "controlPoints": [],
      "heading": {
        "type": "constant",
        "degrees": 0
      },
      "color": "#4e79a7",
      "locked": false,
      "waitBeforeMs": 0,
      "waitAfterMs": 0,
      "waitBeforeName": "",
      "waitAfterName": "",
      "name": "L_SPILL_WALL_ON along the audience wall to L_SPILL_SWEEP_END (intake first)"
    },
    {
      "kind": "atomic",
      "id": "ls-exit",
      "endPoint": {
        "x": 59.2,
        "y": 20.9
      },
      "controlPoints": [],
      "heading": {
        "type": "linear",
        "startDeg": 0,
        "endDeg": 96.1
      },
      "color": "#4e79a7",
      "locked": false,
      "waitBeforeMs": 0,
      "waitAfterMs": 0,
      "waitBeforeName": "",
      "waitAfterName": "",
      "name": "L_SPILL_SWEEP_END to RIGHT_AUTO_HIVE"
    },
    {
      "id": "l-under-hive-park",
      "color": "#4e79a7",
      "name": "under hive park to LEFT_AUTO_PARK",
      "locked": false,
      "waitBeforeMs": 0,
      "waitAfterMs": 0,
      "waitBeforeName": "",
      "waitAfterName": "",
      "kind": "atomic",
      "endPoint": {
        "x": 17,
        "y": 124
      },
      "controlPoints": [
        {
          "x": 58.5,
          "y": 50
        },
        {
          "x": 64.5,
          "y": 80
        },
        {
          "x": 63.5,
          "y": 105
        },
        {
          "x": 62,
          "y": 124
        },
        {
          "x": 40,
          "y": 124
        }
      ],
      "heading": {
        "type": "piecewise",
        "piecewiseHeading": {
          "segments": [
            {
              "startProgress": 0,
              "endProgress": 0.1,
              "interpolationType": "linear",
              "parameters": {
                "startDeg": 96.1,
                "endDeg": 90
              }
            },
            {
              "startProgress": 0.1,
              "endProgress": 0.62,
              "interpolationType": "constant",
              "parameters": {
                "degrees": 90
              }
            },
            {
              "startProgress": 0.62,
              "endProgress": 0.86,
              "interpolationType": "linear",
              "parameters": {
                "startDeg": 90,
                "endDeg": 180
              }
            },
            {
              "startProgress": 0.86,
              "endProgress": 1,
              "interpolationType": "constant",
              "parameters": {
                "degrees": 180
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
      "lineId": "ls-pre"
    },
    {
      "kind": "path",
      "lineId": "ls-down"
    },
    {
      "kind": "path",
      "lineId": "ls-sweep"
    },
    {
      "kind": "path",
      "lineId": "ls-exit"
    },
    {
      "kind": "path",
      "lineId": "l-under-hive-park"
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
        "LaunchAllAimed",
        "LaunchOne",
        "SpinUp",
        "PickFlower",
        "GardenGather"
      ],
      "conditions": [
        "Empty",
        "IntakeFull",
        "LeftCellUp",
        "RightCellUp",
        "CellUp",
        "Tip",
        "CameraBlind",
        "Always"
      ],
      "events": [
        "Tip"
      ],
      "typicalS": {
        "LaunchAll": 4.5,
        "LaunchAllAimed": 4.5,
        "LaunchOne": 0.5,
        "SpinUp": 0.1,
        "PickFlower": 4,
        "GardenGather": 5
      }
    },
    "points": {
      "LEFT_START": [
        62.3,
        133.8,
        270
      ],
      "RIGHT_AUTO_HIVE": [
        59.2,
        20.9,
        96.1
      ],
      "LEFT_AUTO_PARK": [
        17,
        124,
        180
      ],
      "L_SPILL_WALL_ON": [
        20.0,
        10.0,
        0
      ],
      "L_SPILL_LAUNCH": [
        30.0,
        128.0,
        270
      ],
      "L_SPILL_SWEEP_END": [
        54.0,
        10.0,
        0
      ]
    },
    "pathEnds": {
      "ls-pre": "L_SPILL_LAUNCH",
      "ls-down": "L_SPILL_WALL_ON",
      "ls-sweep": "L_SPILL_SWEEP_END",
      "ls-exit": "RIGHT_AUTO_HIVE",
      "l-under-hive-park": "LEFT_AUTO_PARK"
    },
    "cards": [
      {
        "id": "ls-spin",
        "kind": "action",
        "name": "SpinUp"
      },
      {
        "id": "card-ls-pre",
        "kind": "path",
        "lineId": "ls-pre",
        "park": false
      },
      {
        "id": "ls-wait-left",
        "kind": "firstOf",
        "label": "LEFT up before 11 s? Fire the preloads at it; otherwise keep them for RIGHT",
        "rows": [
          {
            "when": [
              "LeftCellUp"
            ],
            "cards": [
              {
                "id": "ls-preloads",
                "kind": "action",
                "name": "LaunchAllAimed",
                "timeoutS": 4
              }
            ]
          },
          {
            "afterMs": 11000,
            "matchClock": true,
            "cards": []
          }
        ]
      },
      {
        "id": "card-ls-down",
        "kind": "path",
        "lineId": "ls-down",
        "park": false,
        "through": true
      },
      {
        "id": "card-ls-sweep",
        "kind": "path",
        "lineId": "ls-sweep",
        "park": false
      },
      {
        "id": "card-ls-exit",
        "kind": "path",
        "lineId": "ls-exit",
        "park": false
      },
      {
        "id": "ls-wait-right",
        "kind": "firstOf",
        "label": "RIGHT up before 22 s? Fire at it",
        "rows": [
          {
            "when": [
              "RightCellUp"
            ],
            "cards": [
              {
                "id": "ls-right",
                "kind": "action",
                "name": "LaunchAll",
                "timeoutS": 1
              }
            ]
          },
          {
            "afterMs": 22000,
            "matchClock": true,
            "cards": []
          }
        ]
      },
      {
        "id": "ls-hold",
        "kind": "firstOf",
        "label": "The partner has left the left end: park at 22.5 s",
        "rows": [
          {
            "afterMs": 22500,
            "matchClock": true,
            "cards": []
          }
        ]
      },
      {
        "id": "card-ls-park",
        "kind": "path",
        "lineId": "l-under-hive-park",
        "park": true
      },
      {
        "id": "L-park-shot-check-right",
        "kind": "firstOf",
        "label": "LEFT up before 27.5 s, otherwise stay parked",
        "rows": [
          {
            "afterMs": 27500,
            "matchClock": true,
            "cards": []
          },
          {
            "when": [
              "LeftCellUp"
            ],
            "cards": [
              {
                "id": "L-park-shot-right",
                "kind": "action",
                "name": "LaunchAllAimed",
                "timeoutS": 4
              }
            ]
          }
        ]
      }
    ],
    "startAt": "LEFT_START",
    "linkPaths": [
      "link-1",
      "link-2",
      "link-3"
    ],
    "parkFrom": {
      "card-l-early-garden": "l-garden-abort-park",
      "card-l-garden-exit": "l-under-hive-park",
      "card-l-rescue": "l-rescue-park"
    },
    "teamSpots": [
      "LEFT_AUTO_HIVE",
      "LEFT_PARK",
      "LEFT_START",
      "RIGHT_AUTO_FIX_TIP",
      "RIGHT_AUTO_HIVE"
    ],
    "exportName": "L-Spill"
  }
}