{
  "version": "2.0.0",
  "timestamp": "2026-12-10T16:57:22.672Z",
  "startPoint": {
    "x": 62.3,
    "y": 133.8,
    "locked": false,
    "headingDeg": 270
  },
  "lines": [
    {
      "id": "lsp-park",
      "color": "#76b7b2",
      "name": "LEFT_START to L_WALL_PARK, bent clear of the SCORING FLOWER",
      "locked": false,
      "waitBeforeMs": 0,
      "waitAfterMs": 0,
      "waitBeforeName": "",
      "waitAfterName": "",
      "kind": "atomic",
      "endPoint": {
        "x": 9.8,
        "y": 118
      },
      "controlPoints": [
        {
          "x": 56,
          "y": 118
        }
      ],
      "heading": {
        "type": "constant",
        "degrees": 270
      }
    },
    {
      "id": "link-1",
      "name": "Link (never driven)",
      "color": "#6b7280",
      "kind": "atomic",
      "endPoint": {
        "x": 62.3,
        "y": 133.8
      },
      "controlPoints": [],
      "heading": {
        "type": "constant",
        "degrees": 270
      }
    },
    {
      "id": "lsp-park-low",
      "color": "#76b7b2",
      "name": "LEFT_START to L_WALL_PARK_LOW, bent clear of the SCORING FLOWER, down the wall",
      "locked": false,
      "waitBeforeMs": 0,
      "waitAfterMs": 0,
      "waitBeforeName": "",
      "waitAfterName": "",
      "kind": "atomic",
      "endPoint": {
        "x": 9.8,
        "y": 96
      },
      "controlPoints": [
        {
          "x": 56,
          "y": 118
        },
        {
          "x": 12,
          "y": 116
        }
      ],
      "heading": {
        "type": "constant",
        "degrees": 270
      }
    }
  ],
  "shapes": [],
  "sequence": [
    {
      "kind": "path",
      "lineId": "lsp-park"
    },
    {
      "kind": "path",
      "lineId": "link-1"
    },
    {
      "kind": "path",
      "lineId": "lsp-park-low"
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
        "LaunchAllAimed": 2.5
      }
    },
    "points": {
      "LEFT_START": [
        62.3,
        133.8,
        270
      ],
      "L_WALL_PARK": [
        9.8,
        118,
        270
      ],
      "L_WALL_PARK_LOW": [
        9.8,
        96,
        270
      ]
    },
    "pathEnds": {
      "lsp-park": "L_WALL_PARK",
      "lsp-park-low": "L_WALL_PARK_LOW"
    },
    "cards": [
      {
        "id": "c-spinup",
        "kind": "action",
        "name": "SpinUp"
      },
      {
        "id": "c-shoot-at",
        "kind": "firstOf",
        "label": "Shoots at 7 s: waits on the start spot until then (TIP 1 in, LEFT up)",
        "rows": [
          {
            "afterMs": 7000,
            "matchClock": true,
            "cards": []
          }
        ]
      },
      {
        "id": "c-launch",
        "kind": "action",
        "name": "LaunchAllAimed"
      },
      {
        "id": "c-park-at",
        "kind": "firstOf",
        "label": "Parks at 9 s: off the start spot before R-RightUnderHive comes up under the HIVE",
        "rows": [
          {
            "afterMs": 9000,
            "matchClock": true,
            "cards": []
          }
        ]
      },
      {
        "id": "c-park-choice",
        "kind": "firstOf",
        "label": "Park: LEFT_HIGH (high on the wall; R-RightUnderHive parks RIGHT_LOW) or RIGHT_LOW (low on the wall; R-RightUnderHive parks LEFT_HIGH)",
        "rows": [
          {
            "when": [
              "Park"
            ],
            "label": "LEFT_HIGH",
            "cards": [
              {
                "id": "c-park",
                "kind": "path",
                "lineId": "lsp-park",
                "park": true
              }
            ]
          },
          {
            "afterMs": 0,
            "label": "RIGHT_LOW",
            "cards": [
              {
                "id": "c-park-low",
                "kind": "path",
                "lineId": "lsp-park-low",
                "park": true
              }
            ]
          }
        ],
        "choice": "Park"
      }
    ],
    "startAt": "LEFT_START",
    "linkPaths": [
      "link-1"
    ],
    "teamSpots": [
      "LEFT_START"
    ],
    "exportName": "L-ShootPark"
  }
}