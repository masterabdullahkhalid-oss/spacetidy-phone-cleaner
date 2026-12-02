package com.kmtech.spacetidy.common.forensics

import com.kmtech.spacetidy.common.files.APathLookup

suspend fun FileForensics.identifyArea(lookup: APathLookup<*>) = identifyArea(lookup.lookedUp)