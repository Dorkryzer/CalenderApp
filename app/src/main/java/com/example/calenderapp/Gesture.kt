package com.example.calenderapp

import android.graphics.PointF

data class Gesture(val start: PointF) {
    var end: PointF = start
}