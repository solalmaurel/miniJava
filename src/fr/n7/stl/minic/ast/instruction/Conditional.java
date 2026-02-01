/**
 * 
 */
package fr.n7.stl.minic.ast.instruction;

import java.util.Optional;

import fr.n7.stl.minic.ast.Block;
import fr.n7.stl.minic.ast.SemanticsUndefinedException;
import fr.n7.stl.minic.ast.expression.Expression;
import fr.n7.stl.minic.ast.instruction.declaration.FunctionDeclaration;
import fr.n7.stl.minic.ast.scope.Declaration;
import fr.n7.stl.minic.ast.scope.HierarchicalScope;
import fr.n7.stl.minic.ast.type.AtomicType;
import fr.n7.stl.minic.ast.type.Type;
import fr.n7.stl.tam.ast.Fragment;
import fr.n7.stl.tam.ast.Register;
import fr.n7.stl.tam.ast.TAMFactory;
import fr.n7.stl.util.Logger;

/**
 * Implementation of the Abstract Syntax Tree node for a conditional instruction.
 * @author Marc Pantel
 *
 */
public class Conditional implements Instruction {

	protected Expression condition;
	protected Block thenBranch;
	protected Block elseBranch;

	public Conditional(Expression _condition, Block _then, Block _else) {
		this.condition = _condition;
		this.thenBranch = _then;
		this.elseBranch = _else;
	}

	public Conditional(Expression _condition, Block _then) {
		this.condition = _condition;
		this.thenBranch = _then;
		this.elseBranch = null;
	}

	/* (non-Javadoc)
	 * @see java.lang.Object#toString()
	 */
	@Override
	public String toString() {
		return "if (" + this.condition + " )" + this.thenBranch + ((this.elseBranch != null)?(" else " + this.elseBranch):"");
	}

	/* (non-Javadoc)
	 * @see fr.n7.stl.block.ast.instruction.Instruction#collect(fr.n7.stl.block.ast.scope.Scope)
	 */
	@Override
	public boolean collectAndPartialResolve(HierarchicalScope<Declaration> _scope) {

		boolean cond = this.condition.collectAndPartialResolve(_scope) && this.thenBranch.collectAndPartialResolve(_scope);
		if (this.elseBranch != null) {
			cond = cond && this.elseBranch.collectAndPartialResolve(_scope);
		}

		return cond;
		// throw new SemanticsUndefinedException( "Semantics collect is undefined in Conditional.");
	}

	/* (non-Javadoc)
	 * @see fr.n7.stl.block.ast.instruction.Instruction#collect(fr.n7.stl.block.ast.scope.Scope)
	 */
	@Override
	public boolean collectAndPartialResolve(HierarchicalScope<Declaration> _scope, FunctionDeclaration _container) {
		boolean cond = this.condition.collectAndPartialResolve(_scope) && this.thenBranch.collectAndPartialResolve(_scope, _container);
		if (this.elseBranch != null) {
			cond = cond && this.elseBranch.collectAndPartialResolve(_scope, _container);
		}

		return cond;
	}
	 
	/* (non-Javadoc)
	 * @see fr.n7.stl.block.ast.instruction.Instruction#resolve(fr.n7.stl.block.ast.scope.Scope)
	 */
	@Override
	public boolean completeResolve(HierarchicalScope<Declaration> _scope) {
		boolean cond = this.condition.completeResolve(_scope) && this.thenBranch.completeResolve(_scope);
		if (this.elseBranch != null) {
			cond = cond && this.elseBranch.completeResolve(_scope);
		}

		return cond;
		//throw new SemanticsUndefinedException( "Semantics resolve is undefined in Conditional.");
	}

	/* (non-Javadoc)
	 * @see fr.n7.stl.block.ast.Instruction#checkType()
	 */
	@Override
	public boolean checkType() {
		Type cond = this.condition.getType();
		if (!AtomicType.BooleanType.compatibleWith(cond)) {
			Logger.error("Error in Conditional " + this.condition + ": " + this.condition.getType() + " vs " + AtomicType.BooleanType);
			return false;
		}
		boolean t_then = this.thenBranch.checkType();
		if (this.elseBranch != null) {
			return t_then && this.elseBranch.checkType();
		} else {
			return t_then;
		}
		//throw new SemanticsUndefinedException( "Semantics checkType is undefined in Conditional.");
	}

	/* (non-Javadoc)
	 * @see fr.n7.stl.block.ast.Instruction#allocateMemory(fr.n7.stl.tam.ast.Register, int)
	 */
	@Override
	public int allocateMemory(Register _register, int _offset) {
		this.thenBranch.allocateMemory(_register, _offset);
		if (this.elseBranch != null) {
			this.elseBranch.allocateMemory(_register, _offset);
		}
		return _offset;
		//throw new SemanticsUndefinedException( "Semantics allocateMemory is undefined in Conditional.");
	}

	/* (non-Javadoc)
	 * @see fr.n7.stl.block.ast.Instruction#getCode(fr.n7.stl.tam.ast.TAMFactory)
	 */
	@Override
	public Fragment getCode(TAMFactory _factory) {
		Fragment code = _factory.createFragment();
		
		int label = _factory.createLabelNumber();
		
		code.append(this.condition.getCode(_factory));
		if (this.elseBranch != null) {
			
			code.add(_factory.createJumpIf("ElseBranch_" + label, 0));
			
			code.append(this.thenBranch.getCode(_factory));
			code.add(_factory.createJump("EndIf_" + label));
			code.addSuffix("ElseBranch_" + label );
			
			code.append(this.elseBranch.getCode(_factory));

		} else {
			code.add(_factory.createJumpIf("EndIf_" + label,0 )); 
			code.append(this.thenBranch.getCode(_factory));			
		}

		code.addSuffix("EndIf_" + label);		
		return code;
		// throw new SemanticsUndefinedException( "Semantics getCode is undefined in Conditional.");
	}
}
