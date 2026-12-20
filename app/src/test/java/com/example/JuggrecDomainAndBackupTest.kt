package com.example

import com.example.data.backup.BackupCodec
import com.example.data.backup.BackupFormat
import com.example.data.backup.BackupParseResult
import com.example.domain.DomainCalculator
import com.example.domain.JugglerModel
import com.example.domain.PlayRecord
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class JuggrecDomainAndBackupTest {

    @Test
    fun grapeFormulaMatchesOriginalSpecForAllSevenModels() {
        val myG = 3000
        val diff = 1200
        val bbS = 10
        val bbC = 4
        val bbR = 1
        val rbS = 8
        val rbC = 3
        val myBB = bbS + bbC + bbR // 15
        val myRB = rbS + rbC       // 11

        JugglerModel.selectableModels.forEach { model ->
            val expectedGrapeOut = (3.0 * myG + diff) - (
                myBB * model.bbPayout +
                    myRB * 96.0 +
                    (myG / 7.3) * 3.0 +
                    ((myG / model.cherryProb) + bbC + rbC) * model.cherryPayout
                )
            val actualGrapeOut = DomainCalculator.calculateGrapeOut(
                model = model,
                myG = myG,
                diff = diff,
                myBB = myBB,
                myRB = myRB,
                bbC = bbC,
                rbC = rbC,
            )
            assertNotNull("Expected non-null grapeOut for ${model.key}", actualGrapeOut)
            assertEquals(model.key, expectedGrapeOut, actualGrapeOut!!, 1e-6)

            val calc = DomainCalculator.calculateForInput(
                model = model,
                prevG = 500,
                totalG = 500 + myG,
                prevBB = 2,
                prevRB = 1,
                diff = diff,
                bbS = bbS,
                bbC = bbC,
                bbR = bbR,
                rbS = rbS,
                rbC = rbC,
            )
            assertEquals(myG, calc.myG)
            assertEquals(17, calc.allBB)
            assertEquals(12, calc.allRB)
            val expectedDenom = myG / (expectedGrapeOut / 8.0)
            assertEquals(expectedDenom, calc.grapeDenom!!, 1e-6)
            assertEquals(((myG * 3.0 + diff) / (myG * 3.0)) * 100.0, calc.payoutPercent!!, 1e-6)
        }
    }

    @Test
    fun guardsPreventNegativeGamesAndNegativeGrapeDenominator() {
        val calcInvertedGames = DomainCalculator.calculateForInput(
            model = JugglerModel.MY5,
            prevG = 2000,
            totalG = 1000,
            prevBB = 0,
            prevRB = 0,
            diff = -500,
            bbS = 0,
            bbC = 0,
            bbR = 0,
            rbS = 0,
            rbC = 0,
        )
        assertEquals(0, calcInvertedGames.myG)
        assertEquals("1/-", calcInvertedGames.grapeText)
        assertEquals("-.-%", calcInvertedGames.payoutText)

        val calcHugeLoss = DomainCalculator.calculateForInput(
            model = JugglerModel.IM_EX,
            prevG = 0,
            totalG = 100,
            prevBB = 2,
            prevRB = 2,
            diff = -1000,
            bbS = 2,
            bbC = 0,
            bbR = 0,
            rbS = 2,
            rbC = 0,
        )
        assertNull(calcHugeLoss.grapeDenom)
        assertEquals("1/-", calcHugeLoss.grapeText)
    }

    @Test
    fun summarizeFiltersAndBuildsChartPointsAccurately() {
        val r1 = PlayRecord(
            ts = 1000L,
            model = "my5",
            date = "2026-12-01",
            prevG = 0,
            totalG = 2000,
            diff = -500,
            bbS = 5,
            bbC = 2,
            bbR = 0,
            rbS = 4,
            rbC = 1,
            selTags = listOf("設定狙い", "特日"),
        )
        val r2 = PlayRecord(
            ts = 2000L,
            model = "my5",
            date = "2026-12-05",
            prevG = 500,
            totalG = 3500,
            diff = 1500,
            bbS = 10,
            bbC = 3,
            bbR = 1,
            rbS = 8,
            rbC = 2,
            selTags = listOf("設定狙い"),
        )
        val r3 = PlayRecord(
            ts = 3000L,
            model = "imEX",
            date = "2026-12-10",
            prevG = 0,
            totalG = 1000,
            diff = 300,
            bbS = 3,
            bbC = 1,
            bbR = 0,
            rbS = 2,
            rbC = 1,
            selTags = listOf("履歴打ち"),
        )

        val filtered = DomainCalculator.filterRecords(
            records = listOf(r1, r2, r3),
            model = JugglerModel.MY5,
            startDate = "2026-12-01",
            endDate = "2026-12-31",
            requiredTags = setOf("設定狙い"),
        )
        assertEquals(listOf(2000L, 1000L), filtered.map { it.ts })

        val summary = DomainCalculator.summarize(filtered)
        assertEquals(2, summary.count)
        assertEquals(1, summary.winCount)
        assertEquals(50.0, summary.winRatePercent, 1e-6)
        assertEquals(5000, summary.sumG)
        assertEquals(1000, summary.sumDiff)
        assertEquals(21, summary.sumBb)
        assertEquals(15, summary.sumRb)

        val chartPoints = DomainCalculator.buildChartPoints(filtered)
        assertEquals(3, chartPoints.size)
        assertTrue(chartPoints[0].isStart)
        assertEquals(0, chartPoints[0].cumulativeDiff)
        assertEquals(-500, chartPoints[1].cumulativeDiff)
        assertEquals(1000, chartPoints[2].cumulativeDiff)
    }

    @Test
    fun legacyBackupRoundTripAndAutoTagRestoration() {
        val original = listOf(
            PlayRecord(
                ts = 1700000000001L,
                model = "my5",
                date = "2026-12-01",
                prevG = 200,
                totalG = 3200,
                prevBB = 1,
                prevRB = 0,
                diff = 850,
                bbS = 9,
                bbC = 3,
                bbR = 1,
                rbS = 7,
                rbC = 2,
                selTags = listOf("設定狙い", "マイホ特定日"),
            ),
            PlayRecord(
                ts = 1700000000002L,
                model = "happy3",
                date = "2026-12-02",
                prevG = 0,
                totalG = 1500,
                prevBB = 0,
                prevRB = 0,
                diff = -300,
                bbS = 3,
                bbC = 1,
                bbR = 0,
                rbS = 2,
                rbC = 1,
                selTags = listOf("ガックン有り", "末尾7"),
            ),
        )

        val exportedJson = BackupCodec.exportLegacyJson(original)
        val result = BackupCodec.parsePreview(
            rawJson = exportedJson,
            existingTimestamps = setOf(1700000000001L),
            existingMasterTags = setOf("設定狙い", "ガックン有り"),
        )
        assertTrue(result is BackupParseResult.Success)
        val preview = (result as BackupParseResult.Success).preview
        assertEquals(BackupFormat.LEGACY, preview.format)
        assertEquals(2, preview.records.size)
        assertEquals(0, preview.skippedCount)
        assertEquals(1, preview.duplicateCount)
        assertEquals(listOf("マイホ特定日", "末尾7"), preview.restoredTagsFromRecords)
        assertEquals(original, preview.records)
    }

    @Test
    fun legacyImportSkipsMalformedRowsAndParsesStringifiedNumbers() {
        val messyLegacy = """
            [
              {
                "ts": 1700000100000,
                "model": "girls2",
                "date": "2026-12-10",
                "prevG": "100",
                "totalG": "2100",
                "diff": "-450",
                "bbS": 4,
                "selTags": ["カスタムA", ""]
              },
              { "ts": 1700000200000, "model": "ALL", "date": "2026-12-11" },
              { "ts": 1700000300000, "model": "unknownModel", "date": "2026-12-11" },
              { "ts": 1700000400000, "model": "mr", "date": "not-a-date" }
            ]
        """.trimIndent()

        val result = BackupCodec.parsePreview(
            rawJson = messyLegacy,
            existingTimestamps = emptySet(),
            existingMasterTags = emptySet(),
        )
        assertTrue(result is BackupParseResult.Success)
        val preview = (result as BackupParseResult.Success).preview
        assertEquals(1, preview.records.size)
        assertEquals(3, preview.skippedCount)
        val rec = preview.records.first()
        assertEquals("girls2", rec.model)
        assertEquals(100, rec.prevG)
        assertEquals(2100, rec.totalG)
        assertEquals(-450, rec.diff)
        assertEquals(listOf("カスタムA"), rec.selTags)
        assertEquals(listOf("カスタムA"), preview.restoredTagsFromRecords)
    }

    @Test
    fun fullBackupRoundTripPreservesMasterTagOrder() {
        val tags = listOf("イベント", "未使用タグ", "設定狙い")
        val records = listOf(
            PlayRecord(
                ts = 1700000999000L,
                model = "fun2",
                date = "2026-12-15",
                totalG = 2500,
                diff = 600,
                bbS = 8,
                rbS = 6,
                selTags = listOf("設定狙い", "履歴外タグ"),
            ),
        )
        val json = BackupCodec.exportFullJson(records, tags)
        val parsed = BackupCodec.parsePreview(
            rawJson = json,
            existingTimestamps = emptySet(),
            existingMasterTags = setOf("設定狙い"),
        )
        assertTrue(parsed is BackupParseResult.Success)
        val preview = (parsed as BackupParseResult.Success).preview
        assertEquals(BackupFormat.FULL, preview.format)
        assertEquals(tags, preview.allDeclaredMasterTags)
        assertEquals(listOf("イベント", "未使用タグ"), preview.newDeclaredMasterTags)
        assertEquals(listOf("履歴外タグ"), preview.restoredTagsFromRecords)
        assertEquals(
            listOf("イベント", "未使用タグ", "履歴外タグ"),
            preview.tagsToAdd(setOf("設定狙い"), restoreFromRecords = true),
        )
        assertEquals(
            listOf("イベント", "未使用タグ"),
            preview.tagsToAdd(setOf("設定狙い"), restoreFromRecords = false),
        )
    }

    @Test
    fun startOfCurrentWeekIsValidDateAndNotAfterToday() {
        val today = com.example.ui.util.DateUtils.todayString()
        val weekStart = com.example.ui.util.DateUtils.startOfCurrentWeekString()
        assertTrue(Regex("""^\d{4}-\d{2}-\d{2}$""").matches(weekStart))
        assertTrue("Expected weekStart ($weekStart) <= today ($today)", weekStart <= today)
    }

    @Test
    fun themeModeMappingDefaultsToDark() {
        assertEquals(
            com.example.data.local.AppThemeMode.DARK,
            com.example.data.local.AppThemeMode.fromPref(null),
        )
        assertEquals(
            com.example.data.local.AppThemeMode.DARK,
            com.example.data.local.AppThemeMode.fromPref("dark"),
        )
        assertEquals(
            com.example.data.local.AppThemeMode.LIGHT,
            com.example.data.local.AppThemeMode.fromPref("light"),
        )
    }
}
