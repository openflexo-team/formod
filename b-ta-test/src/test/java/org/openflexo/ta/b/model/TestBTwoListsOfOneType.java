/**
 * 
 * Copyright (c) 2026, Openflexo
 * 
 * This file is part of Gina-core, a component of the software infrastructure 
 * developed at Openflexo.
 * 
 * 
 * Openflexo is dual-licensed under the European Union Public License (EUPL, either 
 * version 1.1 of the License, or any later version ), which is available at 
 * https://joinup.ec.europa.eu/software/page/eupl/licence-eupl
 * and the GNU General Public License (GPL, either version 3 of the License, or any 
 * later version), which is available at http://www.gnu.org/licenses/gpl.html .
 * 
 * You can redistribute it and/or modify under the terms of either of these licenses
 * 
 * If you choose to redistribute it and/or modify under the terms of the GNU GPL, you
 * must include the following additional permission.
 *
 *          Additional permission under GNU GPL version 3 section 7
 *
 *          If you modify this Program, or any covered work, by linking or 
 *          combining it with software containing parts covered by the terms 
 *          of EPL 1.0, the licensors of this Program grant you additional permission
 *          to convey the resulting work. * 
 * 
 * This software is distributed in the hope that it will be useful, but WITHOUT ANY 
 * WARRANTY; without even the implied warranty of MERCHANTABILITY or FITNESS FOR A 
 * PARTICULAR PURPOSE. 
 *
 * See http://www.openflexo.org/license.html for details.
 * 
 * 
 * Please contact Openflexo (openflexo-contacts@openflexo.org)
 * or visit www.openflexo.org if you need additional information.
 * 
 */


package org.openflexo.ta.b.model;

import static org.junit.Assert.assertEquals;

import org.junit.Test;
import org.openflexo.ta.b.model.expression.BFunctionExpression;
import org.openflexo.ta.b.model.expression.BIdentifierExpression;
import org.openflexo.ta.b.model.parser.BParser;
import org.openflexo.ta.b.model.substitution.BAssignSubstitution;

/**
 * Edits of a node holding two lists of the same type: the return values and the parameters of an operation, the function and the
 * arguments of a call (both {@code BExpression}). Each list knows its own parsed items (P2PP-D-19): before, the first and the last items
 * were computed over both lists, and an edit of one of them damaged the other ({@code r1op(p1, p2)}, {@code f, b, c)}). Also the removals
 * the update of a list as a zone fixes (P2PP-F-3): a separator written with a space ({@code ", "} for {@code ","}, P2PP-D-24), the last
 * item of a list on several rows.
 */
public class TestBTwoListsOfOneType {

	private BModelFactory factory;

	private BComponent parse(String source) throws Exception {
		factory = new BModelFactory(null, null);
		return BParser.parse(source, factory);
	}

	private BIdentifierExpression id(BComponent c, String name) throws Exception {
		BIdentifierExpression e = factory.makeExpression(BIdentifierExpression.class, c);
		e.setIdentifier(name);
		return e;
	}

	private static BOperation op(BComponent c) {
		return c.getOperations().get(0);
	}

	private static BFunctionExpression call(BComponent c) {
		return (BFunctionExpression) ((BAssignSubstitution) op(c).getOperationBody()).getRightExpressions().get(0);
	}

	private static final String OPERATION = "MACHINE M\nOPERATIONS\n\tr1, r2 <-- op(p1, p2) = skip\nEND";
	private static final String CALL = "MACHINE M\nVARIABLES\n\tx\nOPERATIONS\n\top = x := f(a, b, c)\nEND";

	@Test
	public void lastReturnValueRemoved() throws Exception {
		BComponent c = parse(OPERATION);
		op(c).removeFromReturnValues(op(c).getReturnValues().get(1));
		assertEquals(OPERATION.replace("r1, r2", "r1"), c.getBPrettyPrint());
	}

	@Test
	public void firstParameterRemoved() throws Exception {
		BComponent c = parse(OPERATION);
		op(c).removeFromParameters(op(c).getParameters().get(0));
		assertEquals(OPERATION.replace("(p1, p2)", "(p2)"), c.getBPrettyPrint());
	}

	@Test
	public void onlyParameterReplaced() throws Exception {
		String source = "MACHINE M\nOPERATIONS\n\tr <-- op(p) = skip\nEND";
		BComponent c = parse(source);
		op(c).removeFromParameters(op(c).getParameters().get(0));
		op(c).addToParameters(id(c, "q"));
		assertEquals(source.replace("op(p)", "op(q)"), c.getBPrettyPrint());
	}

	@Test
	public void firstArgumentRemoved() throws Exception {
		BComponent c = parse(CALL);
		call(c).removeFromParameters(call(c).getParameters().get(0));
		assertEquals(CALL.replace("f(a, b, c)", "f(b, c)"), c.getBPrettyPrint());
	}

	@Test
	public void onlyArgumentReplaced() throws Exception {
		String source = "MACHINE M\nVARIABLES\n\tx\nOPERATIONS\n\top = x := f(a)\nEND";
		BComponent c = parse(source);
		call(c).removeFromParameters(call(c).getParameters().get(0));
		call(c).addToParameters(id(c, "z"));
		assertEquals(source.replace("f(a)", "f(z)"), c.getBPrettyPrint());
	}

	/** P2PP-D-24: the separator of the next item goes with the space the source writes after it */
	@Test
	public void firstReturnValueRemoved() throws Exception {
		String source = "MACHINE M\nOPERATIONS\n\tr1, r2 <-- op(p1) = skip\nEND";
		BComponent c = parse(source);
		op(c).removeFromReturnValues(op(c).getReturnValues().get(0));
		assertEquals(source.replace("r1, r2", "r2"), c.getBPrettyPrint());
	}

	/** P2PP-D-24, on both sides of an assignment */
	@Test
	public void firstItemsOfAnAssignmentRemoved() throws Exception {
		String source = "MACHINE M\nVARIABLES\n\tx, y\nOPERATIONS\n\top = x, y := 1, 2\nEND";
		BComponent c = parse(source);
		BAssignSubstitution assign = (BAssignSubstitution) op(c).getOperationBody();
		assign.removeFromLeftExpressions(assign.getLeftExpressions().get(0));
		assign.removeFromRightExpressions(assign.getRightExpressions().get(0));
		assertEquals(source.replace("x, y := 1, 2", "y := 2"), c.getBPrettyPrint());
	}

	/** The last operation removed: the end-of-row comment of the one before stays, with no blank row added */
	@Test
	public void lastOperationRemoved() throws Exception {
		String source = "MACHINE M\nOPERATIONS\n\top1 = skip;\n\top2 = skip; // two\n\top3 = skip\nEND";
		BComponent c = parse(source);
		c.removeFromOperations(c.getOperations().get(2));
		assertEquals("MACHINE M\nOPERATIONS\n\top1 = skip;\n\top2 = skip // two\nEND", c.getBPrettyPrint());
	}
}
