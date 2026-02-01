/**
 * 
 */
package fr.n7.stl.minic.ast.instruction;

import java.util.HashMap;

import fr.n7.stl.minic.ast.SemanticsUndefinedException;
import fr.n7.stl.minic.ast.expression.Expression;
import fr.n7.stl.minic.ast.instruction.declaration.FunctionDeclaration;
import fr.n7.stl.minic.ast.scope.Declaration;
import fr.n7.stl.minic.ast.scope.HierarchicalScope;
import fr.n7.stl.minic.ast.type.AtomicType;
import fr.n7.stl.tam.ast.Fragment;
import fr.n7.stl.tam.ast.Library;
import fr.n7.stl.tam.ast.Register;
import fr.n7.stl.tam.ast.TAMFactory;
import fr.n7.stl.tam.ast.TAMInstruction;

/**
 * Implementation of the Abstract Syntax Tree node for a printer instruction.
 * @author Marc Pantel
 *
 */
public class Printer implements Instruction {

	protected Expression parameter;

	public Printer(Expression _value) {
		this.parameter = _value;
	}

	/* (non-Javadoc)
	 * @see java.lang.Object#toString()
	 */
	@Override
	public String toString() {
		return "print " + this.parameter + ";\n";
	}
	
	/* (non-Javadoc)
	 * @see fr.n7.stl.block.ast.instruction.Instruction#collect(fr.n7.stl.block.ast.scope.Scope)
	 */
	@Override
	public boolean collectAndPartialResolve(HierarchicalScope<Declaration> _scope) {
		// throw new SemanticsUndefinedException( "Semantics collect is undefined in Printer.");
		return this.parameter.collectAndPartialResolve(_scope);
	}
	
	@Override
	public boolean collectAndPartialResolve(HierarchicalScope<Declaration> _scope, FunctionDeclaration _container) {
		return this.collectAndPartialResolve(_scope,_container);
	}
	
	/* (non-Javadoc)
	 * @see fr.n7.stl.block.ast.instruction.Instruction#resolve(fr.n7.stl.block.ast.scope.Scope)
	 */
	@Override
	public boolean completeResolve(HierarchicalScope<Declaration> _scope) {
		// throw new SemanticsUndefinedException( "Semantics resolve is undefined in Printer.");
		return this.parameter.completeResolve(_scope);
	}

	/* (non-Javadoc)
	 * @see fr.n7.stl.block.ast.Instruction#checkType()
	 */
	@Override
	public boolean checkType() {
		// throw new SemanticsUndefinedException("Semantics checkType undefined in Printer.");
		return true;
	}

	/* (non-Javadoc)
	 * @see fr.n7.stl.block.ast.Instruction#allocateMemory(fr.n7.stl.tam.ast.Register, int)
	 */
	@Override
	public int allocateMemory(Register _register, int _offset) {
		// throw new SemanticsUndefinedException("Semantics allocateMemory undefined in Printer.");
		return _offset + this.parameter.getType().length();
	}

	/* (non-Javadoc)
	 * @see fr.n7.stl.block.ast.Instruction#getCode(fr.n7.stl.tam.ast.TAMFactory)
	 */
	@Override
	public Fragment getCode(TAMFactory _factory) {
		// throw new SemanticsUndefinedException("Semantics getCode undefined in Printer.");
		HashMap<AtomicType, TAMInstruction> types = new HashMap<>();
		types.put(AtomicType.BooleanType, Library.BOut);
		types.put(AtomicType.IntegerType, Library.IOut);
		types.put(AtomicType.StringType, Library.SOut);
		types.put(AtomicType.CharacterType, Library.COut);
		
		Fragment f = _factory.createFragment();
		f.append(this.parameter.getCode(_factory));


		// for ( AtomicType type : types.keySet()) {
		// 	f.add(types.get(type));
		// 	break;
		// }

		if (this.parameter.getType() instanceof AtomicType) {
			AtomicType type = (AtomicType) this.parameter.getType();
			
			if (type.compatibleWith(AtomicType.BooleanType)) {
				f.add(Library.BOut);  
			} else if (type.compatibleWith(AtomicType.IntegerType)) {
				f.add(Library.IOut);  
			} else if (type.compatibleWith(AtomicType.StringType)) {
				f.add(Library.SOut);  
			} else if (type.compatibleWith(AtomicType.CharacterType)) {
				f.add(Library.COut);  
			} else {
				throw new SemanticsUndefinedException("Unsupported type for print: " + type);
			}
		} else {
			throw new SemanticsUndefinedException("Unsupported type for print: " + this.parameter.getType());
		}
		
		f.add(_factory.createLoadL('\n'));
		f.add(Library.COut);

		// Ajouter une instruction neutre pour éviter que addSuffix 
		// ajoute des étiquettes à Library.COut (singleton partagé)
		f.add(_factory.createPop(0, 0)); //BRICOLAGE POUR ÉVITER LES ÉTIQUETTES
		
		return f;
	}

}
