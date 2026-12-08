package org.cytoscape.diffusion.internal.rest;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(title = "Diffusion Result Columns")
public class DiffusionResultColumns {
	
	@Schema(description = "The node column containing the result of the diffusion process, corresponding to d in the diffusion equation.", requiredMode = Schema.RequiredMode.REQUIRED, example = "diffusion_output_heat")
	public String heatColumn;
	@Schema(description = "The node column containing rank according to output heat. This column is recommended for analysis, as it is very robust to parameter choice.", requiredMode = Schema.RequiredMode.REQUIRED, example = "diffusion_output_rank")
	public String rankColumn;
	
	public DiffusionResultColumns() {};
	
	public DiffusionResultColumns(String heatColumn, String rankColumn) {
		this.heatColumn = heatColumn;
		this.rankColumn = rankColumn;
	}
}
