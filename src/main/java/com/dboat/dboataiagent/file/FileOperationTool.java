package com.dboat.dboataiagent.file;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.io.IORuntimeException;
import com.dboat.dboataiagent.constant.FileConstant;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;

/**
 * 文件操作工具类 提供读写文件的功能
 */
public class FileOperationTool {

	private final static String FILE_DIR = FileConstant.FILE_SAVE_DIR + "/file";

	@Tool(description = "Read content from a file")
	public static String readFile(@ToolParam(description = "Name of file to read") String fileName) {
		String filePath = FILE_DIR + "/" + fileName;
		String utf8String;
		try {
			utf8String = FileUtil.readUtf8String(filePath);
		} catch (IORuntimeException e) {
			return "Error reading file："+ filePath + "，" + e.getMessage();
		}
		return utf8String;
	}

	@Tool(description = "Write content to a file")
	public static String wirteFile(@ToolParam(description = "Name of the file to write") String fileName,
								   @ToolParam(description = "Content to write to the file") String content) {
		String filePath = FILE_DIR + "/" + fileName;
		try {
			// 创建目录
			FileUtil.mkdir(FILE_DIR);
			FileUtil.writeUtf8String(content, filePath);
		} catch (IORuntimeException e) {
			return "Error writing file："+ filePath + "，" + e.getMessage();
		}
		return "Successfully writed file："+ filePath;
	}

}
