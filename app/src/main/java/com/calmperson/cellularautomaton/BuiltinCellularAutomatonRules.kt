package com.calmperson.cellularautomaton

enum class BuiltinCellularAutomatonRules(
    val ruleName: String,
    private val fileName: String
) {

    LIFE("Life", "life.rule"),
    GENERATIONS("Generations", "generations.rule"),
    VOTE("Vote", "vote.rule"),
    START_WARS("Start Wars", "start_wars.rule"),
    HODGE("Hodge", "hodge.rule"),
    CYCLIC("Cyclic", "cyclic.rule"),
    BRAIN("Brain", "brain.rule"),
    GREENBERG_HASTINGS("Greenberg Hastings", "greenberg_hastings.rule"),
    DISSIPATION("Dissipation", "dissipation.rule"),
    RANCH("Ranch", "ranch.rule"),
    MITE("Mite", "mite.rule"),
    HPP_GAS("Hpp gas", "hpp_gas.rule"),
    FOREST("Forest", "forest.rule"),
    ANT("Ant", "ant.rule"),
    NLUKY("NLUKY", "nluky.rule"),
    VENUS("Venus","venus.rule");

    fun load(): String {
        val resource = object {}.javaClass.getResource("/builtin_ca_rules/$fileName") ?: throw IllegalArgumentException("Rule script not found: /builtin_ca_rules/$fileName")
        return resource.readText()
    }

}