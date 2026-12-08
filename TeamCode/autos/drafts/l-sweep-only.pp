{
  "version": "2.0.0",
  "timestamp": "2026-12-08T22:49:41.966Z",
  "startPoint": {
    "x": 59.2,
    "y": 20.9,
    "locked": false,
    "headingDeg": 96.1
  },
  "lines": [
    {
      "id": "l-sweep-up",
      "color": "#59a14f",
      "name": "sweep 1: straight up under the HIVE to L_SWEEP_TOP by the scoring-table wall (intake leading)",
      "locked": false,
      "waitBeforeMs": 0,
      "waitAfterMs": 0,
      "waitBeforeName": "",
      "waitAfterName": "",
      "kind": "atomic",
      "endPoint": {
        "x": 61,
        "y": 128
      },
      "controlPoints": [
        {
          "x": 58.5,
          "y": 50
        },
        {
          "x": 61,
          "y": 80
        },
        {
          "x": 61,
          "y": 110
        }
      ],
      "heading": {
        "type": "piecewise",
        "piecewiseHeading": {
          "segments": [
            {
              "startProgress": 0,
              "endProgress": 0.15,
              "interpolationType": "linear",
              "parameters": {
                "startDeg": 96.1,
                "endDeg": 90
              }
            },
            {
              "startProgress": 0.15,
              "endProgress": 1,
              "interpolationType": "constant",
              "parameters": {
                "degrees": 90
              }
            }
          ]
        }
      }
    },
    {
      "id": "l-sweep-back",
      "color": "#edc948",
      "name": "sweep 2: back up, down and left under the FLOWER to L_SWEEP_BACK",
      "locked": false,
      "waitBeforeMs": 0,
      "waitAfterMs": 0,
      "waitBeforeName": "",
      "waitAfterName": "",
      "kind": "atomic",
      "endPoint": {
        "x": 42,
        "y": 119
      },
      "controlPoints": [],
      "heading": {
        "type": "constant",
        "degrees": 90
      }
    },
    {
      "id": "l-sweep-corner",
      "color": "#f28e2b",
      "name": "sweep 3: into the corner at L_SWEEP_CORNER, nose to the corner",
      "locked": false,
      "waitBeforeMs": 0,
      "waitAfterMs": 0,
      "waitBeforeName": "",
      "waitAfterName": "",
      "kind": "atomic",
      "endPoint": {
        "x": 16,
        "y": 131
      },
      "controlPoints": [
        {
          "x": 30,
          "y": 121
        }
      ],
      "heading": {
        "type": "linear",
        "startDeg": 90,
        "endDeg": 145
      }
    },
    {
      "id": "l-sweep-park",
      "color": "#4e79a7",
      "name": "sweep 4: strafe down into LEFT_AUTO_PARK, nose to the wall",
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
      "controlPoints": [],
      "heading": {
        "type": "linear",
        "startDeg": 145,
        "endDeg": 180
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
      "lineId": "l-sweep-up"
    },
    {
      "kind": "path",
      "lineId": "l-sweep-back"
    },
    {
      "kind": "path",
      "lineId": "l-sweep-corner"
    },
    {
      "kind": "path",
      "lineId": "l-sweep-park"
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
      "RIGHT_AUTO_HIVE": [
        59.2,
        20.9,
        96.1
      ],
      "L_SWEEP_TOP": [
        61,
        128,
        90
      ],
      "L_SWEEP_BACK": [
        42,
        119,
        90
      ],
      "L_SWEEP_CORNER": [
        16,
        131,
        145
      ],
      "LEFT_AUTO_PARK": [
        17,
        124,
        180
      ]
    },
    "pathEnds": {
      "l-sweep-up": "L_SWEEP_TOP",
      "l-sweep-back": "L_SWEEP_BACK",
      "l-sweep-corner": "L_SWEEP_CORNER",
      "l-sweep-park": "LEFT_AUTO_PARK"
    },
    "cards": [
      {
        "id": "card-l-sweep-up",
        "kind": "path",
        "lineId": "l-sweep-up",
        "park": false
      },
      {
        "id": "card-l-sweep-back",
        "kind": "path",
        "lineId": "l-sweep-back",
        "park": false
      },
      {
        "id": "card-l-sweep-corner",
        "kind": "path",
        "lineId": "l-sweep-corner",
        "park": false
      },
      {
        "id": "card-l-sweep-park",
        "kind": "path",
        "lineId": "l-sweep-park",
        "park": true
      }
    ],
    "startAt": "RIGHT_AUTO_HIVE",
    "teamSpots": [
      "RIGHT_AUTO_HIVE"
    ],
    "exportName": "L-Sweep-Only"
  }
}