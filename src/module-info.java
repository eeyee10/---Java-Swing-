/**
 * GomokuGame 模块描述
 */
module GomokuGame {
	requires java.desktop;
	requires com.formdev.flatlaf;
	
	opens gomoku to com.formdev.flatlaf;
}
