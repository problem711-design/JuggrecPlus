package app.juggrecplus.domain

import java.util.Locale
import kotlin.math.roundToLong

data class InputCalculation(
    val myG: Int,
    val myBB: Int,
    val myRB: Int,
    val myTotalBonus: Int,
    val allBB: Int,
    val allRB: Int,
    val allTotalBonus: Int,
    val grapeOut: Double?,
    val grapeCount: Double?,
    val grapeDenom: Double?,
    val manualGrapeDenom: Double?,
    val totalCherryCount: Int,
    val cherryProbText: String,
    val cherryCoincideText: String,
    val payoutPercent: Double?,
    val myCombinedText: String,
    val myBbText: String,
    val myRbText: String,
    val allCombinedText: String,
    val allBbText: String,
    val allRbText: String,
    val grapeText: String,
    val manualGrapeText: String,
    val payoutText: String,
    val flagProbTexts: Map<FlagType, String>,
)

data class PeriodSummary(
    val count: Int,
    val winCount: Int,
    val winRatePercent: Double,
    val sumG: Int,
    val sumDiff: Int,
    val sumBbS: Int,
    val sumBbC: Int,
    val sumBbR: Int,
    val sumRbS: Int,
    val sumRbC: Int,
    val sumGrape: Int,
    val sumCherrySolo: Int,
    val sumBb: Int,
    val sumRb: Int,
    val sumTotalBonus: Int,
    val payoutPercent: Double?,
    val virtualGrapeDenom: Double?,
    val manualGrapeDenom: Double?,
    val combinedGrapeDenom: Double?,
    val manualGrapeGames: Int,
    val manualCherryGames: Int,
    val sumCherryOverlap: Int,
    val sumCherryTotal: Int,
    val cherryProbText: String,
    val cherryCoincideText: String,
    val winRateText: String,
    val payoutText: String,
    val virtualGrapeText: String,
    val manualGrapeText: String,
    val combinedGrapeText: String,
    val combinedProbText: String,
    val bbProbText: String,
    val rbProbText: String,
    val bbSoloProbText: String,
    val bbCherryProbText: String,
    val bbRareProbText: String,
    val rbSoloProbText: String,
    val rbCherryProbText: String,
    val grapeProbText: String,
    val cherrySoloProbText: String,
)

data class ChartPoint(
    val index: Int,
    val label: String,
    val date: String,
    val modelName: String,
    val sessionDiff: Int,
    val cumulativeDiff: Int,
    val isStart: Boolean,
)

object DomainCalculator {
    private const val REPLAY_RATE = 7.3
    private const val RB_PAYOUT = 96.0
    private const val GRAPE_PAYOUT = 8.0
    private const val IN_PER_GAME = 3.0

    fun calculateGrapeOut(
        model: JugglerModel,
        myG: Int,
        diff: Int,
        myBB: Int,
        myRB: Int,
        bbC: Int,
        rbC: Int,
    ): Double? {
        if (!model.isSelectableForPlay || myG <= 0) return null
        val totalOut = IN_PER_GAME * myG + diff
        val bonusOut = myBB * model.bbPayout + myRB * RB_PAYOUT
        val replayOut = (myG / REPLAY_RATE) * IN_PER_GAME
        val cherryOut = ((myG / model.cherryProb) + bbC + rbC) * model.cherryPayout
        return totalOut - (bonusOut + replayOut + cherryOut)
    }

    fun calculatePayoutPercent(myG: Int, diff: Int): Double? {
        if (myG <= 0) return null
        val totalIn = myG * IN_PER_GAME
        return ((totalIn + diff) / totalIn) * 100.0
    }

    fun formatProb(games: Int, count: Int): String {
        if (games <= 0 || count <= 0) return "1/-"
        val denom = (games.toDouble() / count.toDouble()).roundToLong()
        return if (denom <= 0L) "1/-" else "1/$denom"
    }

    fun formatDecimalProb(games: Int, count: Int): String {
        if (games <= 0 || count <= 0) return "1/-"
        val denom = games.toDouble() / count.toDouble()
        if (!denom.isFinite() || denom <= 0.0) return "1/-"
        return String.format(Locale.US, "1/%.1f", denom)
    }

    fun formatGrapeDenom(denom: Double?): String {
        if (denom == null || !denom.isFinite() || denom <= 0.0) return "1/-"
        return String.format(Locale.US, "1/%.2f", denom)
    }

    fun formatPercent(percent: Double?): String {
        if (percent == null || !percent.isFinite()) return "-.-%"
        return String.format(Locale.US, "%.1f%%", percent)
    }

    fun formatPayout(percent: Double?): String = formatPercent(percent)

    fun formatSignedDiff(diff: Int): String = when {
        diff > 0 -> "+%,d".format(Locale.US, diff)
        else -> "%,d".format(Locale.US, diff)
    }

    fun calculateForInput(
        model: JugglerModel,
        prevG: Int,
        totalG: Int,
        prevBB: Int,
        prevRB: Int,
        diff: Int,
        bbS: Int,
        bbC: Int,
        bbR: Int,
        rbS: Int,
        rbC: Int,
        grape: Int = 0,
        cherry: Int = 0,
    ): InputCalculation {
        val myG = (totalG - prevG).coerceAtLeast(0)
        val myBB = bbS + bbC + bbR
        val myRB = rbS + rbC
        val myTotalBonus = myBB + myRB
        val allBB = myBB + prevBB
        val allRB = myRB + prevRB
        val allTotalBonus = allBB + allRB

        val grapeOut = calculateGrapeOut(model, myG, diff, myBB, myRB, bbC, rbC)
        val grapeCount = grapeOut?.let { it / GRAPE_PAYOUT }
        val grapeDenom = if (grapeCount != null && grapeCount > 0.0 && myG > 0) {
            myG.toDouble() / grapeCount
        } else {
            null
        }
        val manualGrapeDenom = if (grape > 0 && myG > 0) {
            myG.toDouble() / grape.toDouble()
        } else {
            null
        }

        val overlapCherry = bbC + rbC
        val totalCherryCount = overlapCherry + cherry
        val cherryProbText = formatDecimalProb(myG, totalCherryCount)
        val cherryCoincidePercent = if (totalCherryCount > 0) {
            (overlapCherry.toDouble() / totalCherryCount.toDouble()) * 100.0
        } else {
            null
        }
        val cherryCoincideText = formatPercent(cherryCoincidePercent)

        val payout = calculatePayoutPercent(myG, diff)

        val flagProbs = mapOf(
            FlagType.BB_SOLO to formatProb(myG, bbS),
            FlagType.BB_CHERRY to formatProb(myG, bbC),
            FlagType.BB_RARE to formatProb(myG, bbR),
            FlagType.RB_SOLO to formatProb(myG, rbS),
            FlagType.RB_CHERRY to formatProb(myG, rbC),
            FlagType.GRAPE to formatGrapeDenom(manualGrapeDenom),
            FlagType.CHERRY_SOLO to formatDecimalProb(myG, cherry),
        )

        return InputCalculation(
            myG = myG,
            myBB = myBB,
            myRB = myRB,
            myTotalBonus = myTotalBonus,
            allBB = allBB,
            allRB = allRB,
            allTotalBonus = allTotalBonus,
            grapeOut = grapeOut,
            grapeCount = grapeCount,
            grapeDenom = grapeDenom,
            manualGrapeDenom = manualGrapeDenom,
            totalCherryCount = totalCherryCount,
            cherryProbText = cherryProbText,
            cherryCoincideText = cherryCoincideText,
            payoutPercent = payout,
            myCombinedText = formatProb(myG, myTotalBonus),
            myBbText = formatProb(myG, myBB),
            myRbText = formatProb(myG, myRB),
            allCombinedText = formatProb(totalG.coerceAtLeast(0), allTotalBonus),
            allBbText = formatProb(totalG.coerceAtLeast(0), allBB),
            allRbText = formatProb(totalG.coerceAtLeast(0), allRB),
            grapeText = formatGrapeDenom(grapeDenom),
            manualGrapeText = formatGrapeDenom(manualGrapeDenom),
            payoutText = formatPayout(payout),
            flagProbTexts = flagProbs,
        )
    }

    fun calculateRecordGrapeDenom(record: PlayRecord): Double? {
        val model = record.modelEnum ?: return null
        val myG = record.myG
        val grapeOut = calculateGrapeOut(
            model = model,
            myG = myG,
            diff = record.diff,
            myBB = record.myBB,
            myRB = record.myRB,
            bbC = record.bbC,
            rbC = record.rbC,
        ) ?: return null
        val grapeCount = grapeOut / GRAPE_PAYOUT
        return if (grapeCount > 0.0) myG.toDouble() / grapeCount else null
    }

    fun summarize(records: List<PlayRecord>): PeriodSummary {
        if (records.isEmpty()) {
            return PeriodSummary(
                count = 0,
                winCount = 0,
                winRatePercent = 0.0,
                sumG = 0,
                sumDiff = 0,
                sumBbS = 0,
                sumBbC = 0,
                sumBbR = 0,
                sumRbS = 0,
                sumRbC = 0,
                sumGrape = 0,
                sumCherrySolo = 0,
                sumBb = 0,
                sumRb = 0,
                sumTotalBonus = 0,
                payoutPercent = null,
                virtualGrapeDenom = null,
                manualGrapeDenom = null,
                combinedGrapeDenom = null,
                manualGrapeGames = 0,
                manualCherryGames = 0,
                sumCherryOverlap = 0,
                sumCherryTotal = 0,
                cherryProbText = "1/-",
                cherryCoincideText = "-.-%",
                winRateText = "0.0%",
                payoutText = "-.-%",
                virtualGrapeText = "1/-",
                manualGrapeText = "1/-",
                combinedGrapeText = "1/-",
                combinedProbText = "1/-",
                bbProbText = "1/-",
                rbProbText = "1/-",
                bbSoloProbText = "1/-",
                bbCherryProbText = "1/-",
                bbRareProbText = "1/-",
                rbSoloProbText = "1/-",
                rbCherryProbText = "1/-",
                grapeProbText = "1/-",
                cherrySoloProbText = "1/-",
            )
        }

        var sumG = 0
        var sumDiff = 0
        var winCount = 0
        var sumBbS = 0
        var sumBbC = 0
        var sumBbR = 0
        var sumRbS = 0
        var sumRbC = 0
        var sumGrape = 0
        var sumCherrySolo = 0

        // Separate denominators so uncounted legacy sessions never dilute manual probabilities.
        var totalVirtualGrapeVal = 0.0
        var virtualGrapeGames = 0
        var manualGrapeGames = 0
        var combinedGrapeVal = 0.0
        var combinedGrapeGames = 0
        var manualCherryGames = 0
        var manualCherryOverlap = 0

        for (r in records) {
            val myG = r.myG
            sumG += myG
            sumDiff += r.diff
            if (r.diff > 0) winCount++
            sumBbS += r.bbS
            sumBbC += r.bbC
            sumBbR += r.bbR
            sumRbS += r.rbS
            sumRbC += r.rbC
            sumGrape += r.grape
            sumCherrySolo += r.cherry

            val model = r.modelEnum
            val grapeOut = if (model != null && myG > 0) {
                calculateGrapeOut(
                    model = model,
                    myG = myG,
                    diff = r.diff,
                    myBB = r.myBB,
                    myRB = r.myRB,
                    bbC = r.bbC,
                    rbC = r.rbC,
                )
            } else null

            if (grapeOut != null) {
                totalVirtualGrapeVal += grapeOut / GRAPE_PAYOUT
                virtualGrapeGames += myG
            }

            if (r.grape > 0 && myG > 0) {
                manualGrapeGames += myG
                combinedGrapeVal += r.grape.toDouble()
                combinedGrapeGames += myG
            } else if (grapeOut != null && myG > 0) {
                combinedGrapeVal += grapeOut / GRAPE_PAYOUT
                combinedGrapeGames += myG
            }

            if (r.cherry > 0 && myG > 0) {
                manualCherryGames += myG
                manualCherryOverlap += (r.bbC + r.rbC)
            }
        }

        val sumBb = sumBbS + sumBbC + sumBbR
        val sumRb = sumRbS + sumRbC
        val sumTotal = sumBb + sumRb
        val winRate = (winCount.toDouble() / records.size.toDouble()) * 100.0
        val payout = calculatePayoutPercent(sumG, sumDiff)
        val virtualGrapeDenom = if (virtualGrapeGames > 0 && totalVirtualGrapeVal > 0.0) {
            virtualGrapeGames.toDouble() / totalVirtualGrapeVal
        } else {
            null
        }
        val manualGrapeDenom = if (manualGrapeGames > 0 && sumGrape > 0) {
            manualGrapeGames.toDouble() / sumGrape.toDouble()
        } else {
            null
        }
        val combinedGrapeDenom = if (combinedGrapeGames > 0 && combinedGrapeVal > 0.0) {
            combinedGrapeGames.toDouble() / combinedGrapeVal
        } else {
            null
        }

        val sumCherryTotal = if (manualCherryGames > 0) manualCherryOverlap + sumCherrySolo else 0
        val cherryProbText = formatDecimalProb(manualCherryGames, sumCherryTotal)
        val cherryCoincidePercent = if (sumCherryTotal > 0) {
            (manualCherryOverlap.toDouble() / sumCherryTotal.toDouble()) * 100.0
        } else {
            null
        }

        return PeriodSummary(
            count = records.size,
            winCount = winCount,
            winRatePercent = winRate,
            sumG = sumG,
            sumDiff = sumDiff,
            sumBbS = sumBbS,
            sumBbC = sumBbC,
            sumBbR = sumBbR,
            sumRbS = sumRbS,
            sumRbC = sumRbC,
            sumGrape = sumGrape,
            sumCherrySolo = sumCherrySolo,
            sumBb = sumBb,
            sumRb = sumRb,
            sumTotalBonus = sumTotal,
            payoutPercent = payout,
            virtualGrapeDenom = virtualGrapeDenom,
            manualGrapeDenom = manualGrapeDenom,
            combinedGrapeDenom = combinedGrapeDenom,
            manualGrapeGames = manualGrapeGames,
            manualCherryGames = manualCherryGames,
            sumCherryOverlap = manualCherryOverlap,
            sumCherryTotal = sumCherryTotal,
            cherryProbText = cherryProbText,
            cherryCoincideText = formatPercent(cherryCoincidePercent),
            winRateText = String.format(Locale.US, "%.1f%%", winRate),
            payoutText = formatPayout(payout),
            virtualGrapeText = formatGrapeDenom(virtualGrapeDenom),
            manualGrapeText = formatGrapeDenom(manualGrapeDenom),
            combinedGrapeText = formatGrapeDenom(combinedGrapeDenom),
            combinedProbText = formatProb(sumG, sumTotal),
            bbProbText = formatProb(sumG, sumBb),
            rbProbText = formatProb(sumG, sumRb),
            bbSoloProbText = formatProb(sumG, sumBbS),
            bbCherryProbText = formatProb(sumG, sumBbC),
            bbRareProbText = formatProb(sumG, sumBbR),
            rbSoloProbText = formatProb(sumG, sumRbS),
            rbCherryProbText = formatProb(sumG, sumRbC),
            grapeProbText = formatGrapeDenom(manualGrapeDenom),
            cherrySoloProbText = formatDecimalProb(manualCherryGames, sumCherrySolo),
        )
    }

    fun filterRecords(
        records: List<PlayRecord>,
        model: JugglerModel,
        startDate: String?,
        endDate: String?,
        requiredTags: Set<String>,
    ): List<PlayRecord> {
        return records
            .filter { r ->
                val modelOk = model == JugglerModel.ALL || r.model == model.key
                val startOk = startDate.isNullOrBlank() || r.date >= startDate
                val endOk = endDate.isNullOrBlank() || r.date <= endDate
                val tagsOk = requiredTags.isEmpty() || requiredTags.all { it in r.selTags }
                modelOk && startOk && endOk && tagsOk
            }
            .sortedWith(compareByDescending<PlayRecord> { it.date }.thenByDescending { it.ts })
    }

    fun buildChartPoints(filteredDesc: List<PlayRecord>): List<ChartPoint> {
        if (filteredDesc.isEmpty()) return emptyList()
        val asc = filteredDesc.sortedWith(compareBy<PlayRecord> { it.date }.thenBy { it.ts })
        var cumulative = 0
        val points = ArrayList<ChartPoint>(asc.size + 1)
        points.add(
            ChartPoint(
                index = 0,
                label = "START",
                date = asc.first().date,
                modelName = "",
                sessionDiff = 0,
                cumulativeDiff = 0,
                isStart = true,
            ),
        )
        asc.forEachIndexed { idx, record ->
            cumulative += record.diff
            val shortDate = if (record.date.length >= 10) record.date.substring(5) else record.date
            points.add(
                ChartPoint(
                    index = idx + 1,
                    label = shortDate,
                    date = record.date,
                    modelName = JugglerModel.displayNameForKey(record.model),
                    sessionDiff = record.diff,
                    cumulativeDiff = cumulative,
                    isStart = false,
                ),
            )
        }
        return points
    }
}
