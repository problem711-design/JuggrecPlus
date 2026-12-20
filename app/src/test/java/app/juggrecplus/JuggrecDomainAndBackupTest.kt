package app.juggrecplus

import app.juggrecplus.data.backup.BackupCodec
import app.juggrecplus.data.backup.BackupFormat
import app.juggrecplus.data.backup.BackupParseResult
import app.juggrecplus.domain.DomainCalculator
import app.juggrecplus.domain.JugglerModel
import app.juggrecplus.domain.PlayRecord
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
        val today = app.juggrecplus.ui.util.DateUtils.todayString()
        val weekStart = app.juggrecplus.ui.util.DateUtils.startOfCurrentWeekString()
        assertTrue(Regex("""^\d{4}-\d{2}-\d{2}$""").matches(weekStart))
        assertTrue("Expected weekStart ($weekStart) <= today ($today)", weekStart <= today)
    }

    @Test
    fun themeModeMappingDefaultsToDark() {
        assertEquals(
            app.juggrecplus.data.local.AppThemeMode.DARK,
            app.juggrecplus.data.local.AppThemeMode.fromPref(null),
        )
        assertEquals(
            app.juggrecplus.data.local.AppThemeMode.DARK,
            app.juggrecplus.data.local.AppThemeMode.fromPref("dark"),
        )
        assertEquals(
            app.juggrecplus.data.local.AppThemeMode.LIGHT,
            app.juggrecplus.data.local.AppThemeMode.fromPref("light"),
        )
    }

    @Test
    fun detailModeCalculatesManualGrapeCherryProbAndOverlapRate() {
        val calc = DomainCalculator.calculateForInput(
            model = JugglerModel.MY5,
            prevG = 1000,
            totalG = 4000, // myG = 3000
            prevBB = 0,
            prevRB = 0,
            diff = 500,
            bbS = 8,
            bbC = 4, // overlap BB = 4
            bbR = 0,
            rbS = 6,
            rbC = 6, // overlap RB = 6 -> total overlap = 10
            grape = 500, // 3000 / 500 = 6.00
            cherry = 90, // total cherry = 90 + 10 = 100 -> 1/30.0, overlap = 10.0%
        )
        assertEquals(3000, calc.myG)
        assertEquals(6.0, calc.manualGrapeDenom!!, 1e-6)
        assertEquals("1/6.00", calc.manualGrapeText)
        assertEquals(100, calc.totalCherryCount)
        assertEquals("1/30.0", calc.cherryProbText)
        assertEquals("10.0%", calc.cherryCoincideText)
    }

    @Test
    fun mixedManualAndLegacySummaryUsesSeparateDenominators() {
        // Legacy session without manual counts (3000G)
        val legacy = PlayRecord(
            ts = 1000L,
            model = "my5",
            date = "2026-12-01",
            prevG = 0,
            totalG = 3000,
            diff = 0,
            bbS = 10,
            bbC = 2,
            rbS = 8,
            rbC = 2,
            grape = 0,
            cherry = 0,
        )
        // Manual counted session (3000G, grape=500 -> 1/6.00, cherry=90 + overlap 10 = 100 -> 1/30.0, overlap 10.0%)
        val manual = PlayRecord(
            ts = 2000L,
            model = "my5",
            date = "2026-12-02",
            prevG = 0,
            totalG = 3000,
            diff = 600,
            bbS = 8,
            bbC = 4,
            rbS = 6,
            rbC = 6,
            grape = 500,
            cherry = 90,
        )

        val summary = DomainCalculator.summarize(listOf(legacy, manual))
        assertEquals(6000, summary.sumG)
        assertEquals(3000, summary.manualGrapeGames)
        assertEquals(3000, summary.manualCherryGames)
        // Manual grape must NOT be diluted by legacy 3000G (6000/500 = 12 would be wrong!)
        assertEquals(6.0, summary.manualGrapeDenom!!, 1e-6)
        assertEquals("1/6.00", summary.manualGrapeText)
        // Cherry must NOT include legacy overlap (4) or legacy games (3000G)
        assertEquals(10, summary.sumCherryOverlap)
        assertEquals(100, summary.sumCherryTotal)
        assertEquals("1/30.0", summary.cherryProbText)
        assertEquals("10.0%", summary.cherryCoincideText)
        // Combined grape mixes manual count (500) + legacy reverse-calculated grape count
        val legacyGrapeCount = DomainCalculator.calculateGrapeOut(
            model = JugglerModel.MY5,
            myG = 3000,
            diff = 0,
            myBB = 12,
            myRB = 10,
            bbC = 2,
            rbC = 2,
        )!! / 8.0
        val expectedCombined = 6000.0 / (500.0 + legacyGrapeCount)
        assertEquals(expectedCombined, summary.combinedGrapeDenom!!, 1e-6)

        // Manual-only filtered summary has only the manual session
        val manualOnly = DomainCalculator.summarize(listOf(legacy, manual).filter { it.hasManualCount })
        assertEquals(1, manualOnly.count)
        assertEquals(3000, manualOnly.sumG)
        assertEquals(600, manualOnly.sumDiff)
    }

    @Test
    fun backupRoundTripPreservesGrapeAndCherryCounts() {
        val original = listOf(
            PlayRecord(
                ts = 1700001000001L,
                model = "my5",
                date = "2026-12-10",
                totalG = 3000,
                diff = 700,
                bbS = 10,
                bbC = 3,
                rbS = 7,
                rbC = 2,
                grape = 512,
                cherry = 84,
                selTags = listOf("設定狙い"),
            ),
            PlayRecord(
                ts = 1700001000002L,
                model = "imEX",
                date = "2026-12-11",
                totalG = 2000,
                diff = -200,
                bbS = 5,
                rbS = 4,
                grape = 0,
                cherry = 0,
            ),
        )

        val legacyJson = BackupCodec.exportLegacyJson(original)
        val parsedLegacy = BackupCodec.parsePreview(legacyJson, emptySet(), emptySet())
        assertTrue(parsedLegacy is BackupParseResult.Success)
        assertEquals(original, (parsedLegacy as BackupParseResult.Success).preview.records)

        val fullJson = BackupCodec.exportFullJson(original, listOf("設定狙い"))
        val parsedFull = BackupCodec.parsePreview(fullJson, emptySet(), emptySet())
        assertTrue(parsedFull is BackupParseResult.Success)
        assertEquals(original, (parsedFull as BackupParseResult.Success).preview.records)

        // Legacy JSON missing grape/cherry keys must default cleanly to 0
        val oldJson = """[{"ts":1700002000000,"model":"my5","date":"2026-11-01","totalG":1000,"diff":100,"bbS":3}]"""
        val parsedOld = BackupCodec.parsePreview(oldJson, emptySet(), emptySet())
        assertTrue(parsedOld is BackupParseResult.Success)
        val rec = (parsedOld as BackupParseResult.Success).preview.records.first()
        assertEquals(0, rec.grape)
        assertEquals(0, rec.cherry)
    }
}
