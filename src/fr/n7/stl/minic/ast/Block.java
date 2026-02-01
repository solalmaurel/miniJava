/**
 * 
 */
package fr.n7.stl.minic.ast;

import java.util.List;

//import org.antlr.v4.semantics.SymbolChecks;

import fr.n7.stl.minic.ast.instruction.Instruction;
import fr.n7.stl.minic.ast.instruction.declaration.FunctionDeclaration;
import fr.n7.stl.minic.ast.scope.Declaration;
import fr.n7.stl.minic.ast.scope.HierarchicalScope;
import fr.n7.stl.minic.ast.scope.SymbolTable;
import fr.n7.stl.tam.ast.Fragment;
import fr.n7.stl.tam.ast.Register;
import fr.n7.stl.tam.ast.TAMFactory;

/**
 * Represents a Block node in the Abstract Syntax Tree node for the Bloc language.
 * Declares the various semantics attributes for the node.
 * 
 * A block contains declarations. It is thus a Scope even if a separate SymbolTable is used in
 * the attributed semantics in order to manage declarations.
 * 
 * @author Marc Pantel
 *
 */
public class Block {

	protected SymbolTable SymbT;

	/**
	 * Sequence of instructions contained in a block.
	 */
	protected List<Instruction> instructions;

	/**
	 * Constructor for a block.
	 */
	public Block(List<Instruction> _instructions) {
		this.instructions = _instructions;
	}
	
	/* (non-Javadoc)
	 * @see java.lang.Object#toString()
	 */
	@Override
	public String toString() {
		String _local = "";
		for (Instruction _instruction : this.instructions) {
			_local += _instruction;
		}
		return "{\n" + _local + "}\n" ;
	}
	
	/**
	 * Inherited Semantics attribute to collect all the identifiers declaration and check
	 * that the declaration are allowed.
	 * @param _scope Inherited Scope attribute that contains the identifiers defined previously
	 * in the context.
	 * @return Synthesized Semantics attribute that indicates if the identifier declaration are
	 * allowed.
	 */
	public boolean collectAndPartialResolve(HierarchicalScope<Declaration> _scope) {
		boolean ok = true;
		SymbT = new SymbolTable(_scope);
		for (Instruction i : this.instructions) {
			ok = ok && i.collectAndPartialResolve(SymbT);
		}
		return ok;
		//throw new SemanticsUndefinedException("Semantics collect is undefined in Block.");
	}
	
	/**
	 * Inherited Semantics attribute to collect all the identifiers declaration and check
	 * that the declaration are allowed.
	 * @param _scope Inherited Scope attribute that contains the identifiers defined previously
	 * in the context.
	 * @param _container Inherited Container attribute that allows to link the return instructions
	 * with the function declaration.
	 * @return Synthesized Semantics attribute that indicates if the identifier declaration are
	 * allowed.
	 */
	public boolean collectAndPartialResolve(HierarchicalScope<Declaration> _scope, FunctionDeclaration _container) {
		boolean ok = true;
		SymbT = new SymbolTable(_scope);
		for (Instruction i : this.instructions) {
			ok = ok && i.collectAndPartialResolve(SymbT,_container);
		}

		
		return ok;
		// throw new SemanticsUndefinedException( "Semantics collect is undefined in Iteration.");
	}
	
	/**
	 * Inherited Semantics attribute to check that all identifiers have been defined and
	 * associate all identifiers uses with their definitions.
	 * @param _scope Inherited Scope attribute that contains the defined identifiers.
	 * @return Synthesized Semantics attribute that indicates if the identifier used in the
	 * block have been previously defined.
	 */
	public boolean completeResolve(HierarchicalScope<Declaration> _scope) {
		boolean ok = true;
		if (SymbT == null) {
			SymbT = new SymbolTable(_scope);
		}
		for (Instruction i : this.instructions) {
			ok = ok && i.completeResolve(SymbT);
		}
		return ok;
		//throw new SemanticsUndefinedException("Semantics resolve is undefined in Block.");
	}

	/**
	 * Synthesized Semantics attribute to check that an instruction if well typed.
	 * @return Synthesized True if the instruction is well typed, False if not.
	 */	
	public boolean checkType() {
		boolean ok = true;
		for (Instruction i : this.instructions) {
			ok = ok && i.checkType();
		}
		return ok;
		// throw new SemanticsUndefinedException("Semantics checkType is undefined in Block.");
	}

	/**
	 * Inherited Semantics attribute to allocate memory for the variables declared in the instruction.
	 * Synthesized Semantics attribute that compute the size of the allocated memory. 
	 * @param _register Inherited Register associated to the address of the variables.
	 * @param _offset Inherited Current offset for the address of the variables.
	 */	
	public void allocateMemory(Register _register, int _offset) {
		int currentOffset = _offset;
		for (Instruction i : this.instructions) {
			currentOffset += i.allocateMemory(_register, currentOffset);
		}
		// for (Instruction i : this.instructions) {
		// 	i.allocateMemory(_register, _offset);
		// }
		//throw new SemanticsUndefinedException("Semantics allocateMemory is undefined in Block.");
	}

	/**
	 * Inherited Semantics attribute to build the nodes of the abstract syntax tree for the generated TAM code.
	 * Synthesized Semantics attribute that provide the generated TAM code.
	 * @param _factory Inherited Factory to build AST nodes for TAM code.
	 * @return Synthesized AST for the generated TAM code.
	 */
	public Fragment getCode(TAMFactory _factory) {
		Fragment code = _factory.createFragment();
		Fragment functionsCode = _factory.createFragment();
		
		// Séparer les fonctions du code principal
		boolean hasFunctions = false;
		for (Instruction i : this.instructions) {
			if (i instanceof FunctionDeclaration) {
				functionsCode.append(i.getCode(_factory));
				hasFunctions = true;
			} else {
				code.append(i.getCode(_factory));
			}
		}
		
		// Si il y a des fonctions, ajouter un saut pour éviter de tomber dedans
		if (hasFunctions) {
			// Ajouter un saut à la fin du code principal pour éviter les fonctions
			code.add(_factory.createJump("end_program"));
			// Ajouter le code des fonctions
			code.append(functionsCode);
			// Ajouter le label de fin
			code.addSuffix("end_program");
		}
		
		return code;
		//throw new SemanticsUndefinedException("Semantics generateCode is undefined in Block.");
	}

}
