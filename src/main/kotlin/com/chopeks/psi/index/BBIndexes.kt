package com.chopeks.psi.index

import com.intellij.openapi.roots.ProjectRootManager
import com.intellij.openapi.vfs.VfsUtilCore
import com.intellij.openapi.vfs.findPsiFile
import com.intellij.openapi.vfs.toNioPathOrNull
import com.intellij.psi.PsiFile
import com.intellij.psi.search.GlobalSearchScope
import com.intellij.util.indexing.FileBasedIndex
import com.intellij.util.indexing.ID

object BBIndexes {
	val resourceFiles = arrayOf("png", "wav", "ogg")
	val Inheritance = ID.create<String, String>("${javaClass.packageName}.InheritanceIndex")
	val BBClassSymbols = ID.create<String, String>("${javaClass.packageName}.BBClassSymbols")
	val BBGlobalSymbols = ID.create<String, String>("${javaClass.packageName}.BBGlobalSymbols")
	val BBClassReferences = ID.create<String, Void?>("${javaClass.packageName}.BBClassReferences")
	val BBResources = ID.create<String, Void?>("${javaClass.packageName}.BBResourcesIndex")

	private fun relativeSourcePath(file: PsiFile): String? {
		val virtualFile = file.virtualFile ?: return null
		val projectPath = ProjectRootManager.getInstance(file.project).contentSourceRoots
			.firstOrNull { VfsUtilCore.isAncestor(it, virtualFile, false) }?.toNioPathOrNull()
			?: return null
		val path = virtualFile.toNioPathOrNull()
			?: return null
		return projectPath.relativize(path).toString()
	}

	fun querySymbols(file: PsiFile): List<String> {
		val relative = relativeSourcePath(file) ?: return emptyList()
		return FileBasedIndex.getInstance().getValues(BBClassSymbols, relative, GlobalSearchScope.allScope(file.project)).joinToString("$$")
			.split("$$")
	}

	fun querySymbolFiles(file: PsiFile): List<PsiFile> {
		val relative = relativeSourcePath(file) ?: return emptyList()
		val files = mutableListOf<PsiFile>()
		FileBasedIndex.getInstance().getFilesWithKey(BBClassReferences, setOf(relative), {
			it.findPsiFile(file.project)?.let(files::add); true
		}, GlobalSearchScope.allScope(file.project))
		return files
	}

	fun queryGlobalSymbols(file: PsiFile, reference: String): List<String> {
		val ret = FileBasedIndex.getInstance().getValues(BBGlobalSymbols, reference, GlobalSearchScope.allScope(file.project)).mapNotNull {
			it.split("@@").firstOrNull()?.split("$$")
		}.flatten().toSet().toList()
		if (ret.isNotEmpty())
			return ret
		// if it's empty, it's highly likely it's partial reference, trim it and retry
		return if ("." in reference) {
			queryGlobalSymbols(file, reference.substringBeforeLast(".")).let {
				if (it.all { it == "<eof>" }) emptyList() else it
			}
		} else {
			if (reference.isNotBlank()) queryGlobalSymbols(file, "::") else emptyList()
		}
	}

	fun queryGlobalSymbol(file: PsiFile, reference: String): List<String> {
		return FileBasedIndex.getInstance().getValues(BBGlobalSymbols, reference, GlobalSearchScope.allScope(file.project)).mapNotNull {
			it.split("@@").lastOrNull()
		}.toList()
	}

}
