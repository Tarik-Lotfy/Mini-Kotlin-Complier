import lexer.Lexer
import parser.Node
import parser.Parser
import javax.swing.*
import javax.swing.tree.DefaultMutableTreeNode
import javax.swing.tree.DefaultTreeModel
import javax.swing.tree.TreePath
import java.awt.*

fun main() {
    SwingUtilities.invokeLater {
        createUI()
    }
}

// =========================
// Convert Node → Swing Tree
// =========================
fun convertToSwingNode(node: Node): DefaultMutableTreeNode {
    val swingNode = DefaultMutableTreeNode(node.name)

    for (child in node.children) {
        swingNode.add(convertToSwingNode(child))
    }

    return swingNode
}

// =========================
// Expand all tree nodes
// =========================
fun expandAll(tree: JTree, parent: TreePath) {
    val node = parent.lastPathComponent as javax.swing.tree.TreeNode

    if (node.childCount >= 0) {
        for (i in 0 until node.childCount) {
            val child = node.getChildAt(i)
            expandAll(tree, parent.pathByAddingChild(child))
        }
    }

    tree.expandPath(parent)
}

// =========================
// UI
// =========================
fun createUI() {
    val frame = JFrame("Mini Kotlin Compiler")
    frame.defaultCloseOperation = JFrame.EXIT_ON_CLOSE
    frame.setSize(1000, 600)

    val bgColor = Color(30, 30, 30)
    val textColor = Color(220, 220, 220)
    val accentColor = Color(70, 130, 180)

    // =========================
    // Input Area
    // =========================
    val inputArea = JTextArea()
    inputArea.background = bgColor
    inputArea.foreground = textColor
    inputArea.caretColor = textColor
    inputArea.font = Font("Consolas", Font.PLAIN, 14)

    val inputScroll = JScrollPane(inputArea)
    inputScroll.border = BorderFactory.createTitledBorder("Input Code")

    // =========================
    // Output Area
    // =========================
    val outputArea = JTextArea()
    outputArea.isEditable = false
    outputArea.background = bgColor
    outputArea.foreground = textColor
    outputArea.font = Font("Consolas", Font.PLAIN, 14)

    val outputScroll = JScrollPane(outputArea)
    outputScroll.border = BorderFactory.createTitledBorder("Output")

    // =========================
    // Left Panel (Input + Output)
    // =========================
    val leftSplit = JSplitPane(JSplitPane.VERTICAL_SPLIT, inputScroll, outputScroll)
    leftSplit.dividerLocation = 300

    // =========================
    // Parse Tree (Right side)
    // =========================
    val treeRoot = DefaultMutableTreeNode("Parse Tree")
    val tree = JTree(treeRoot)
    val treeScroll = JScrollPane(tree)
    treeScroll.border = BorderFactory.createTitledBorder("Parse Tree")

    // =========================
    // Main Split (Left vs Right)
    // =========================
    val mainSplit = JSplitPane(JSplitPane.HORIZONTAL_SPLIT, leftSplit, treeScroll)
    mainSplit.dividerLocation = 500

    // =========================
    // Run Button
    // =========================
    val runButton = JButton("Run ")
    runButton.background = accentColor
    runButton.foreground = Color.WHITE
    runButton.font = Font("Arial", Font.BOLD, 14)

    runButton.addActionListener {
        val code = inputArea.text

        try {
            // Tokens (optional display)
            val lexerForTokens = Lexer(code)
            val tokens = StringBuilder()

            var token = lexerForTokens.getNextToken()
            while (token.type.name != "EOF") {
                tokens.append(token).append("\n")
                token = lexerForTokens.getNextToken()
            }

            // Parse
            val parser = Parser(Lexer(code))
            val rootNode = parser.parse()

            // Convert to Swing Tree
            val swingRoot = convertToSwingNode(rootNode)
            tree.model = DefaultTreeModel(swingRoot)

            // Expand FULL tree (fix applied)
            expandAll(tree, TreePath(swingRoot))

            // Output text
            outputArea.text = "Parsing Successful\n\nTokens:\n$tokens"

        } catch (e: Exception) {
            outputArea.text = "Error: ${e.message}"
            tree.model = DefaultTreeModel(DefaultMutableTreeNode("Error"))
        }
    }

    // =========================
    // Layout
    // =========================
    val bottomPanel = JPanel()
    bottomPanel.background = bgColor
    bottomPanel.add(runButton)

    val mainPanel = JPanel(BorderLayout())
    mainPanel.background = bgColor
    mainPanel.add(mainSplit, BorderLayout.CENTER)
    mainPanel.add(bottomPanel, BorderLayout.SOUTH)

    frame.contentPane = mainPanel
    frame.isVisible = true
}