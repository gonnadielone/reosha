// what the canvas draws: the saved graph, plus a node per source and the quality behind it on a split stream or download

package com.reosha.player.ui.screens.settings.appmanager

import com.reosha.player.modules.graph.AudioStage
import com.reosha.player.modules.graph.AppGraph
import com.reosha.player.modules.graph.GraphNode
import com.reosha.player.modules.graph.GraphWire
import com.reosha.player.modules.graph.NodeKind
import com.reosha.player.modules.graph.Slot
import com.reosha.player.modules.graph.SlotView
import com.reosha.player.modules.graph.SplitNodes

internal object GraphScene {

    // a source's cable is there unless it's paused in the slot, its quality's cable unless that quality node is unplugged
    fun expand(graph: AppGraph, slots: Map<Slot, SlotView>): AppGraph {
        val nodes = graph.nodes.toMutableList()
        val wires = graph.wires.toMutableList()
        for (slot in Slot.entries) {
            if (!graph.isSplit(slot)) continue
            val view = slots[slot] ?: continue
            for (row in view.rows) {
                val source = SplitNodes.sourceId(slot, row.id)
                nodes += GraphNode(source, NodeKind.Source)
                if (!row.paused) wires += GraphWire(slot.nodeId, row.id, source)
                if (slot == Slot.Stream) {
                    val audio = SplitNodes.audioId(row.id)
                    nodes += GraphNode(audio, NodeKind.AudioLab)
                    if (AudioStage.Chain.wire !in graph.bypassedFx[row.id].orEmpty()) {
                        wires += GraphWire(source, SplitNodes.AudioSocket, audio)
                    }
                }
                val quality = view.qualities[row.id] ?: continue
                val qualityNode = SplitNodes.qualityId(slot, row.id)
                nodes += GraphNode(qualityNode, NodeKind.Quality)
                if (quality.plugged) wires += GraphWire(source, SplitNodes.QualitySocket, qualityNode)
            }
        }
        return graph.copy(nodes = nodes, wires = wires)
    }
}
