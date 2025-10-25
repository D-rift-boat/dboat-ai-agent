package com.dboat.dboataiagent.tool;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TerminalOperationToolTest {

	@Test
	void executeTerminalCommand() {
		TerminalOperationTool terminalOperationTool = new TerminalOperationTool();
		String res = terminalOperationTool.executeTerminalCommand("ipconfig");
		System.out.println(res);
	}
}