package com.pokedex.app.domain.logic

import com.pokedex.app.domain.model.EvolutionCondition
import com.pokedex.app.domain.model.EvolutionNode

data class EvolutionEdge(
    val from: EvolutionNode,
    val to: EvolutionNode,
    val conditions: List<EvolutionCondition>
)

object EvolutionFormatter {

    fun isSingleStage(root: EvolutionNode): Boolean = root.evolvesTo.isEmpty()

    fun flattenEvolutionEdges(root: EvolutionNode): List<EvolutionEdge> {
        val edges = mutableListOf<EvolutionEdge>()
        val visited = HashSet<Int>()

        fun walk(node: EvolutionNode) {
            if (!visited.add(node.dexNumber)) return
            for (child in node.evolvesTo) {
                edges.add(
                    EvolutionEdge(
                        from = node,
                        to = child,
                        conditions = child.conditions
                    )
                )
                walk(child)
            }
        }

        walk(root)
        return edges
    }
}
