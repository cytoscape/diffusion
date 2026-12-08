package org.cytoscape.diffusion.internal.rest;

import org.cytoscape.diffusion.internal.DiffusionDocumentation;
import org.cytoscape.diffusion.internal.task.DiffuseSelectedTask;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Parameters for passing to DiffuseSelectedWithOptionsTask
 * 
 * @author davidotasek
 *
 */
@Schema(title = "Diffusion Parameters", description = "Parameters for Diffusion analysis")
public class DiffusionParameters {
	@Schema(description = DiffusionDocumentation.HEAT_COLUMN_NAME_LONG_DESCRIPTION, example = DiffuseSelectedTask.DIFFUSION_INPUT_COL_NAME)
	public String heatColumnName;
	@Schema(description = DiffusionDocumentation.TIME_LONG_DESCRIPTION, example = "0.1")
	public Double time;
}
