package org.cytoscape.diffusion.internal.ui;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

import org.cytoscape.diffusion.internal.util.DiffusionResult;
import org.cytoscape.diffusion.internal.util.DiffusionTable;
import org.cytoscape.model.CyColumn;
import org.cytoscape.model.CyNetwork;
import org.cytoscape.model.CyNode;
import org.cytoscape.model.CyRow;
import org.cytoscape.model.CyTable;
import org.junit.Test;

public class HeatSelectionPanelTest {

	private static final String RANK = "diffusion_output_rank";
	private static final String HEAT = "diffusion_output_heat";

	/** The indexes of the selected nodes. */
	private final Set<Integer> selected = new TreeSet<>();

	/** A network whose nodes have these heats, and ranks from 0 as the service returns them. */
	private DiffusionTable createTable(boolean hasRanks, Double... heats) {
		CyTable table = mock(CyTable.class);
		List<CyRow> rows = new ArrayList<>();
		for (int i = 0; i < heats.length; i++) {
			final int index = i;
			CyRow row = mock(CyRow.class);
			when(row.get(HEAT, Double.class)).thenReturn(heats[i]);
			doAnswer(call -> call.getArgument(1) ? selected.add(index) : selected.remove(index))
					.when(row).set(eq(CyNetwork.SELECTED), anyBoolean());
			when(table.getMatchingRows(RANK, i)).thenReturn(Arrays.asList(row));
			rows.add(row);
		}
		if (!hasRanks)
			when(table.getMatchingRows(eq(RANK), any())).thenThrow(new NullPointerException());
		when(table.getAllRows()).thenReturn(rows);

		CyColumn column = mock(CyColumn.class);
		when(column.getValues(Double.class)).thenReturn(Arrays.asList(heats));
		when(table.getColumn(HEAT)).thenReturn(column);

		CyNetwork network = mock(CyNetwork.class);
		when(network.getNodeCount()).thenReturn(heats.length);
		when(network.getTable(CyNode.class, CyNetwork.LOCAL_ATTRS)).thenReturn(table);

		DiffusionTable diffusionTable = new DiffusionTable(network);
		diffusionTable.setDiffusionResult("diffusion_output", new DiffusionResult(network, RANK, HEAT));
		return diffusionTable;
	}

	@Test
	public void testSliderCoversTheHeatOfAllNodes() {
		DiffusionTable table = createTable(true, 0.9, 0.3, 0.1);
		assertEquals(0.9, table.getCurrentResult().getMaxHeat(), 0);
		assertEquals(0.1, table.getCurrentResult().getMinHeat(), 0);

		HeatSelectionPanel panel = new HeatSelectionPanel(table, "Heat");
		assertEquals(Set.of(0), selected);
		panel.thresholdSlider.setValue(200);
		assertEquals(Set.of(0, 1), selected);
		panel.thresholdSlider.setValue(1000);
		assertEquals(Set.of(0), selected);
	}

	@Test
	public void testNodeWithoutHeat() {
		HeatSelectionPanel panel = new HeatSelectionPanel(createTable(true, 0.9, 0.3, null), "Heat");
		panel.thresholdSlider.setValue(0);
		assertEquals(Set.of(0, 1), selected);
	}

	@Test
	public void testRankColumnDeleted() {
		new HeatSelectionPanel(createTable(false, 0.9, 0.3), "Heat");
		assertEquals(Set.of(0), selected);
	}
}
