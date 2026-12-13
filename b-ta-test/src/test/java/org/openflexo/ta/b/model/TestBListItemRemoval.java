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
import org.openflexo.ta.b.model.parser.BParser;

/**
 * Removing items of a parsed B list whose separator is the prelude of its items and whose last item has a postlude of its own (the
 * enumerated values of a set: {@code " = {"}, {@code ", "}, {@code ""}, {@code "}"}): the separator of the removed item goes with it
 * (P2PP-D-17)
 */
public class TestBListItemRemoval {

	private static final String SOURCE = String.join("\n", //
			"MACHINE M", //
			"SETS", //
			"\tCOLORS = {red, green, blue}", //
			"END");

	private static BSet colors(BComponent component) {
		return component.getSets().get(0);
	}

	private BModelFactory factory;

	private BComponent parse() throws Exception {
		factory = new BModelFactory(null, null);
		return BParser.parse(SOURCE, factory);
	}

	@Test
	public void lastValueRemoved() throws Exception {
		BComponent component = parse();
		BSet set = colors(component);
		set.removeFromEnumeratedValues(set.getEnumeratedValues().get(2));
		assertEquals(SOURCE.replace("{red, green, blue}", "{red, green}"), component.getBPrettyPrint());
	}

	@Test
	public void middleValueRemoved() throws Exception {
		BComponent component = parse();
		BSet set = colors(component);
		set.removeFromEnumeratedValues(set.getEnumeratedValues().get(1));
		assertEquals(SOURCE.replace("{red, green, blue}", "{red, blue}"), component.getBPrettyPrint());
	}

	@Test
	public void firstValueRemoved() throws Exception {
		BComponent component = parse();
		BSet set = colors(component);
		set.removeFromEnumeratedValues(set.getEnumeratedValues().get(0));
		assertEquals(SOURCE.replace("{red, green, blue}", "{green, blue}"), component.getBPrettyPrint());
	}

	@Test
	public void lastValueRemovedOneAdded() throws Exception {
		BComponent component = parse();
		BSet set = colors(component);
		set.removeFromEnumeratedValues(set.getEnumeratedValues().get(2));
		set.addToEnumeratedValues(factory.makeSetValue("black"));
		assertEquals(SOURCE.replace("{red, green, blue}", "{red, green, black}"), component.getBPrettyPrint());
	}

	@Test
	public void twoLastValuesRemoved() throws Exception {
		BComponent component = parse();
		BSet set = colors(component);
		set.removeFromEnumeratedValues(set.getEnumeratedValues().get(2));
		set.removeFromEnumeratedValues(set.getEnumeratedValues().get(1));
		assertEquals(SOURCE.replace("{red, green, blue}", "{red}"), component.getBPrettyPrint());
	}
}
