package parser

data class Node(
    val name: String,
    val children: MutableList<Node> = mutableListOf()
)
